package com.dex.srp.exception.handler;

import com.dex.srp.domain.ErrorCode;
import com.dex.srp.domain.ErrorResponseDTO;
import com.dex.srp.util.TraceIdProvider;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.jspecify.annotations.NonNull;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.stereotype.Component;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Map;

@Component
@RequiredArgsConstructor
public class RestAuthenticationEntryPoint implements AuthenticationEntryPoint {

    private final ObjectProvider<TraceIdProvider> traceIdProvider;

    private final ObjectMapper objectMapper;

    @Override
    public void commence(
            @NonNull HttpServletRequest request,
            @NonNull HttpServletResponse response,
            @NonNull AuthenticationException ex
    ) throws IOException {
        ErrorCode errorCode = ErrorCode.AUTHENTICATION_FAILED;

        TraceIdProvider localTraceIdProvider = this.traceIdProvider.getIfAvailable();
        String traceId = localTraceIdProvider != null ? localTraceIdProvider.getTraceId() : null;
        ErrorResponseDTO responseBody = new ErrorResponseDTO(errorCode.name(), errorCode.getDefaultMessage(), request.getRequestURI(), Map.of(), OffsetDateTime.now(ZoneOffset.UTC), traceId);
        response.setContentType("application/json");
        response.setStatus(errorCode.getHttpStatus().value());
        response.getWriter().write(objectMapper.writeValueAsString(responseBody));

    }
}
