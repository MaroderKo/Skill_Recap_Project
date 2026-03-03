package com.dex.srp.aspects;

import com.dex.srp.annotation.AuditAction;
import com.dex.srp.security.JwtAuthentication;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;

import java.util.Arrays;

@Aspect
@Component
@Slf4j
public class AuditAspect {

    private static String getUsername() {
        Authentication userAuthentication = SecurityContextHolder.getContext().getAuthentication();
        String username;
        if (userAuthentication instanceof JwtAuthentication authentication && authentication.isAuthenticated() && authentication.getPrincipal() != null) {
            username = authentication.getPrincipal().username() != null && !authentication.getPrincipal().username().isEmpty() ? authentication.getPrincipal().username() : authentication.getPrincipal().email();
        } else {
            username = "anonymous";
        }
        return username;
    }

    @Around("@annotation(auditAction)")
    public Object auditAction(ProceedingJoinPoint joinPoint, AuditAction auditAction) throws Throwable {
        StringBuilder logBuilder = new StringBuilder();
        String username = getUsername();
        logBuilder.append("Audit Execution info: ");
        logBuilder.append(" Action name: ").append(auditAction.value().isBlank() ? joinPoint.getSignature().getName() : auditAction.value());
        var arguments = joinPoint.getArgs();
        if (auditAction.showArguments()) logBuilder.append(" Arguments: ").append(Arrays.toString(arguments));
        logBuilder.append(" User: ").append(username);
        long startTime = System.currentTimeMillis();
        long endTime;
        try {
            Object result = joinPoint.proceed();
            if (auditAction.showResult()) logBuilder.append(" Result: ").append(result);
            return result;
        } catch (RuntimeException e) {
            logBuilder.append(" Result: ").append("Failed: ").append(e.getMessage());
            throw e;
        } finally {
            endTime = System.currentTimeMillis();
            logBuilder.append(" Time execution: ").append(endTime - startTime).append(" ms");
            log.info(logBuilder.toString());
        }
    }
}
