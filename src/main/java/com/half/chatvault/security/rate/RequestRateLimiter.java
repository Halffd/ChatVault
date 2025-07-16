package com.half.chatvault.security.rate;

import com.half.chatvault.exception.TooManyRequestsException;
import io.github.bucket4j.Bandwidth;
import io.github.bucket4j.Bucket;
import io.github.bucket4j.Bucket4j;
import io.github.bucket4j.Refill;
import jakarta.servlet.http.HttpServletRequest;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.time.Duration;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Aspect for rate limiting API requests.
 * Uses a token bucket algorithm to limit the number of requests per client.
 */
@Aspect
@Component
@Slf4j
public class RequestRateLimiter {

    private final Map<String, Bucket> cache = new ConcurrentHashMap<>();

    @Value("${app.rate.limit.default:100}")
    private int defaultLimit;

    @Value("${app.rate.limit.duration:3600}")
    private int durationInSeconds;

    /**
     * Apply rate limiting to methods annotated with @RateLimited
     */
    @Around("@annotation(com.half.chatvault.security.rate.RateLimited)")
    public Object rateLimit(ProceedingJoinPoint joinPoint) throws Throwable {
        MethodSignature signature = (MethodSignature) joinPoint.getSignature();
        Method method = signature.getMethod();
        RateLimited rateLimited = method.getAnnotation(RateLimited.class);

        // Get the client IP address
        String clientId = getClientId();
        
        // Get or create the bucket for this client
        Bucket bucket = cache.computeIfAbsent(clientId, this::createBucket);

        // Try to consume a token from the bucket
        if (bucket.tryConsume(1)) {
            log.debug("Request allowed for client: {}", clientId);
            return joinPoint.proceed();
        } else {
            log.warn("Rate limit exceeded for client: {}", clientId);
            throw new TooManyRequestsException("Rate limit exceeded. Please try again later.");
        }
    }

    /**
     * Create a new token bucket for a client
     */
    private Bucket createBucket(String clientId) {
        log.debug("Creating rate limit bucket for client: {}", clientId);
        
        // Create a bucket with a fixed number of tokens that refills over time
        Refill refill = Refill.intervally(defaultLimit, Duration.ofSeconds(durationInSeconds));
        Bandwidth limit = Bandwidth.classic(defaultLimit, refill);
        
        return Bucket4j.builder()
                .addLimit(limit)
                .build();
    }

    /**
     * Get a unique identifier for the client
     */
    private String getClientId() {
        try {
            HttpServletRequest request = ((ServletRequestAttributes) RequestContextHolder.currentRequestAttributes()).getRequest();
            
            // Try to get the API key from the header
            String apiKey = request.getHeader("X-API-KEY");
            if (apiKey != null && !apiKey.isBlank()) {
                return "api-key-" + apiKey;
            }
            
            // Try to get the JWT token
            String authHeader = request.getHeader("Authorization");
            if (authHeader != null && authHeader.startsWith("Bearer ")) {
                return "jwt-" + authHeader.substring(7);
            }
            
            // Fall back to IP address
            String ipAddress = request.getHeader("X-Forwarded-For");
            if (ipAddress == null || ipAddress.isEmpty() || "unknown".equalsIgnoreCase(ipAddress)) {
                ipAddress = request.getRemoteAddr();
            } else {
                // X-Forwarded-For can be a comma-separated list of IPs
                ipAddress = ipAddress.split(",")[0].trim();
            }
            
            return "ip-" + ipAddress;
            
        } catch (Exception e) {
            log.error("Error getting client ID: {}", e.getMessage(), e);
            return "unknown";
        }
    }
}
