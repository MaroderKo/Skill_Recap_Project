package com.dex.srp.integration;

import com.dex.srp.domain.ReservationResult;
import com.dex.srp.service.IdempotencyService;
import org.junit.jupiter.api.RepeatedTest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class IdempotencyServiceTest extends BaseIntegrationTest {

    @Autowired
    private IdempotencyService idempotencyService;

    @RepeatedTest(10)
    void ConcurrentTryReserveTest() throws InterruptedException {
        String key = UUID.randomUUID().toString();
        AtomicInteger reservedCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);
        ExecutorService executorService = Executors.newFixedThreadPool(10);
        CountDownLatch start = new CountDownLatch(1);
        CountDownLatch done = new CountDownLatch(10);
        for (int i = 0; i < 10; i++) {
            executorService.submit(() -> {
                try {
                    start.await();
                    if (idempotencyService.tryReserve(key) == ReservationResult.RESERVED) {
                        reservedCount.incrementAndGet();
                    }

                } catch (Throwable t) {
                    errorCount.incrementAndGet();
                } finally {
                    done.countDown();
                }
            });
        }
        start.countDown();
        done.await();
        executorService.shutdown();

        assertThat(reservedCount.get()).isEqualTo(1);
        assertThat(errorCount.get()).isZero();
    }
}
