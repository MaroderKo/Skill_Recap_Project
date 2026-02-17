package com.dex.srp.interceptor;

import com.dex.srp.annotation.Idempotent;
import com.dex.srp.domain.ReservationResult;
import com.dex.srp.exception.DuplicateRequestException;
import com.dex.srp.exception.MissingIdempotencyKeyException;
import com.dex.srp.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.jspecify.annotations.Nullable;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.method.HandlerMethod;
import org.springframework.web.servlet.HandlerInterceptor;

import java.util.Optional;

@Component
@RequiredArgsConstructor
public class IdempotencyInterceptor implements HandlerInterceptor {

    private final IdempotencyService idempotencyService;

    @Value("${idempotency.enabled:true}")
    private boolean idempotencyEnabled;

    private static boolean isKeyMissing(String key) {
        return key == null || key.isBlank();
    }

    @Override
    public boolean preHandle(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler) {
        if (!idempotencyEnabled) return true;
        Optional<Idempotent> annotation = getAnnotation(handler);
        if (annotation.isEmpty()) {
            return true;
        }
        Idempotent idempotent = annotation.get();
        String idempotencyKey = idempotent.header();
        String key = request.getHeader(idempotencyKey);

        if (isKeyMissing(key)) throw new MissingIdempotencyKeyException();

        ReservationResult result = idempotencyService.tryReserve(obfuscateKey(key, request.getMethod(), request.getRequestURI()));
        return switch (result) {
            case RESERVED -> true;
            case IN_PROGRESS -> throw new DuplicateRequestException("Concurrent request is being processed");
            case COMPLETED -> throw new DuplicateRequestException("Request already processed");
        };

    }

    @Override
    public void afterCompletion(@NonNull HttpServletRequest request, @NonNull HttpServletResponse response, @NonNull Object handler, @Nullable Exception ex) throws Exception {
        if (!idempotencyEnabled) return;
        Optional<Idempotent> annotation = getAnnotation(handler);
        if (annotation.isEmpty()) {
            return;
        }
        Idempotent idempotent = annotation.get();
        String idempotencyKey = idempotent.header();
        String key = request.getHeader(idempotencyKey);
        if (isKeyMissing(key)) return;

        String completeKey = obfuscateKey(key, request.getMethod(), request.getRequestURI());

        if (ex == null && response.getStatus() < 500) {
            idempotencyService.markCompleted(completeKey);
        } else {
            idempotencyService.release(completeKey);
        }
    }

    Optional<Idempotent> getAnnotation(Object method) {
        if (method instanceof HandlerMethod handlerMethod) {
            Idempotent idempotent = handlerMethod.getMethodAnnotation(Idempotent.class);
            return Optional.ofNullable(idempotent);
        }
        return Optional.empty();
    }

    private String obfuscateKey(String key, String method, String uri) {
        return key + "|" + method + "|" + uri;
    }
}
