package com.half.chatvault.security.rate;

import java.lang.annotation.*;

/**
 * Annotation to mark methods that should be rate limited.
 * Apply this annotation to controller methods to enable rate limiting.
 */
@Target(ElementType.METHOD)
@Retention(RetentionPolicy.RUNTIME)
@Documented
public @interface RateLimited {
    /**
     * The number of allowed requests per duration.
     * Defaults to 100 requests.
     */
    int value() default 100;
    
    /**
     * The duration in seconds for the rate limit window.
     * Defaults to 3600 seconds (1 hour).
     */
    int duration() default 3600;
    
    /**
     * The type of rate limiting to apply.
     * Defaults to IP-based rate limiting.
     */
    RateLimitType type() default RateLimitType.IP;
    
    /**
     * The name of the rate limit bucket.
     * If not specified, a default name will be generated based on the method signature.
     */
    String name() default "";
}
