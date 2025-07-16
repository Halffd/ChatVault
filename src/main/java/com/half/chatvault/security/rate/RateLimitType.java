package com.half.chatvault.security.rate;

/**
 * Types of rate limiting that can be applied.
 */
public enum RateLimitType {
    /**
     * Rate limit based on the client's IP address.
     * This is the default and recommended for most public APIs.
     */
    IP,
    
    /**
     * Rate limit based on the authenticated user.
     * This requires the user to be authenticated.
     */
    USER,
    
    /**
     * Rate limit based on the API key.
     * The client must provide an API key in the X-API-KEY header.
     */
    API_KEY,
    
    /**
     * Rate limit based on the JWT token.
     * This is useful for authenticated endpoints.
     */
    JWT,
    
    /**
     * Custom rate limiting strategy.
     * The rate limit bucket name must be provided.
     */
    CUSTOM
}
