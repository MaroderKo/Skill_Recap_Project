package com.dex.srp.service;

import com.dex.srp.domain.IdempotencyRecord;
import com.dex.srp.domain.ReservationResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;

@Service
@Slf4j
public class IdempotencyService {
    private final Map<String, IdempotencyRecord> storage = new ConcurrentHashMap<>();

    private final Duration idempotencyProgressTTL;
    private final Duration idempotencyCompletedTTL;

    public IdempotencyService(@Value("${idempotency.TTL.progress:10}") int progressTTL,
                              @Value("${idempotency.TTL.completed:15}") int completedTTL) {
        idempotencyProgressTTL = Duration.ofMinutes(progressTTL);
        idempotencyCompletedTTL = Duration.ofMinutes(completedTTL);
    }

    @Scheduled(fixedRate = 60000)
    public void clearOldRecords() {
        storage.entrySet().removeIf(entry -> entry.getValue().getExpiresAt().isBefore(Instant.now()));
    }

    /**
     * Trying to reserve idempotency key for this request
     *
     * @param key idempotency key
     * @return {@code ReservationResult} of reservation process
     */
    public ReservationResult tryReserve(String key) {
        Instant now = Instant.now();
        AtomicReference<IdempotencyRecord> oldRecord = new AtomicReference<>();
        storage.compute(key, (k, r) -> {
            if (r == null || r.getExpiresAt().isBefore(now)) {
                return new IdempotencyRecord(
                        IdempotencyRecord.IdempotencyStatus.IN_PROGRESS,
                        now.plus(idempotencyProgressTTL));
            }
            oldRecord.set(r);
            return r;
        });
        if (oldRecord.get() == null) {
            return ReservationResult.RESERVED;
        } else if (oldRecord.get().getState() == IdempotencyRecord.IdempotencyStatus.IN_PROGRESS) {
            return ReservationResult.IN_PROGRESS;
        } else {
            return ReservationResult.COMPLETED;
        }
    }

    /**
     * Marking request as completed
     *
     * @param key idempotency key
     */
    public void markCompleted(String key) {
        IdempotencyRecord completedRecord = storage.computeIfPresent(key, (k, r) -> {
            r.setState(IdempotencyRecord.IdempotencyStatus.COMPLETED);
            r.setExpiresAt(Instant.now().plus(idempotencyCompletedTTL));
            return r;
        });
        if (completedRecord == null) {
            log.debug("Idempotency record not present during completion (released or expired): {}", key);
        }
    }

    /**
     * Releasing key from storage
     * Main purpose is when exception thrown during request processing
     *
     * @param key idempotency key
     */
    public void release(String key) {
        storage.remove(key);
    }


}
