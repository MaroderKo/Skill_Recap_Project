package com.dex.srp.unit;

import com.dex.srp.annotation.Idempotent;
import com.dex.srp.domain.ReservationResult;
import com.dex.srp.exception.DuplicateRequestException;
import com.dex.srp.exception.MissingIdempotencyKeyException;
import com.dex.srp.interceptor.IdempotencyInterceptor;
import com.dex.srp.service.IdempotencyService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.method.HandlerMethod;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class IdempotencyInterceptorTest {

    private final String obfuscatedKey = "123|Method|/";
    @Mock
    private IdempotencyService service;
    @Mock
    private HttpServletRequest request;
    @Mock
    private HttpServletResponse response;
    @Mock
    private HandlerMethod method;
    @Mock
    private Exception exception;
    @Mock
    private Idempotent idempotent;
    @InjectMocks
    private IdempotencyInterceptor interceptor;

    @BeforeEach
    void enableIdempotency() {
        ReflectionTestUtils.setField(interceptor, "idempotencyEnabled", true);
    }

    void makeAnnotationExist() {
        when(method.getMethodAnnotation(Idempotent.class))
                .thenReturn(idempotent);
    }

    void makeHeaderExist(String value) {
        makeAnnotationExist();
        when(idempotent.header()).thenReturn("X-Idempotency-Key");
        when(request.getHeader(idempotent.header())).thenReturn(value);
    }

    void configureRequest() {
        when(request.getMethod()).thenReturn("Method");
        when(request.getRequestURI()).thenReturn("/");
    }

    @Test
    void missingAnnotation() {
        when(method.getMethodAnnotation(Idempotent.class))
                .thenReturn(null);

        assertTrue(interceptor.preHandle(request, response, method));
        verifyNoInteractions(service);
    }

    @Test
    void missingHeader() {
        makeAnnotationExist();
        assertThrows(MissingIdempotencyKeyException.class, () -> interceptor.preHandle(request, response, method));
        verifyNoInteractions(service);
    }

    @Test
    void headerIsEmpty() {
        makeHeaderExist("");
        assertThrows(MissingIdempotencyKeyException.class, () -> interceptor.preHandle(request, response, method));
        verifyNoInteractions(service);
    }

    @Test
    void idempotencyKeySuccessfullyReserved() {
        makeHeaderExist("123");
        configureRequest();
        when(service.tryReserve(obfuscatedKey)).thenReturn(ReservationResult.RESERVED);
        assertTrue(interceptor.preHandle(request, response, method));
    }

    @Test
    void idempotencyKeyConcurrentReservation() {
        makeHeaderExist("123");
        configureRequest();
        when(service.tryReserve(obfuscatedKey)).thenReturn(ReservationResult.IN_PROGRESS);
        DuplicateRequestException ex = assertThrows(DuplicateRequestException.class, () -> interceptor.preHandle(request, response, method));
        assertEquals("Concurrent request is being processed", ex.getMessage());
    }

    @Test
    void idempotencyRequestAlreadyProcessed() {
        makeHeaderExist("123");
        configureRequest();
        when(service.tryReserve(obfuscatedKey)).thenReturn(ReservationResult.COMPLETED);
        DuplicateRequestException ex = assertThrows(DuplicateRequestException.class, () -> interceptor.preHandle(request, response, method));
        assertEquals("Request already processed", ex.getMessage());
    }

    @Test
    void afterCompletionWithoutAnnotation() throws Exception {
        when(method.getMethodAnnotation(Idempotent.class)).thenReturn(null);
        interceptor.afterCompletion(request, response, method, null);
        verifyNoInteractions(service);
    }

    @Test
    void afterCompletionNoExceptionGoodResponse() throws Exception {
        makeHeaderExist("123");
        configureRequest();
        when(response.getStatus()).thenReturn(200);
        interceptor.afterCompletion(request, response, method, null);
        verify(service).markCompleted(obfuscatedKey);
    }

    @Test
    void afterCompletionNoExceptionBadResponse() throws Exception {
        makeHeaderExist("123");
        configureRequest();
        when(response.getStatus()).thenReturn(500);
        interceptor.afterCompletion(request, response, method, null);
        verify(service).release(obfuscatedKey);
    }

    @Test
    void afterCompletionWithException() throws Exception {
        makeHeaderExist("123");
        configureRequest();
        interceptor.afterCompletion(request, response, method, exception);
        verify(service).release(obfuscatedKey);
    }
}
