package com.half.chatvault.security;

import org.springframework.security.access.prepost.PreAuthorize;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Custom annotation for method-level security to check if the current user has the required permission.
 * Can be used with Spring's @PreAuthorize annotation.
 */
@Target({ElementType.METHOD, ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@PreAuthorize("@securityService.hasPermission(authentication, #targetId, #permission)")
public @interface HasPermission {
    
    /**
     * The target resource type (e.g., 'USER', 'LOG_SOURCE', 'LOG_ENTRY')
     */
    String resourceType();
    
    /**
     * The permission to check (e.g., 'READ', 'WRITE', 'DELETE')
     */
    String permission();
    
    /**
     * The name of the method parameter that contains the target resource ID.
     * Defaults to "id" if the parameter name is not specified.
     */
    String idParam() default "id";
}
