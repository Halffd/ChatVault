package com.half.chatvault.security;

import com.half.chatvault.model.User;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Optional;

/**
 * Utility class for Spring Security.
 */
public final class SecurityUtils {

    private SecurityUtils() {
        // Private constructor to prevent instantiation
    }

    /**
     * Get the login of the current user.
     *
     * @return the login of the current user
     */
    public static Optional<String> getCurrentUserLogin() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(securityContext.getAuthentication())
                .map(authentication -> {
                    if (authentication.getPrincipal() instanceof UserDetails) {
                        UserDetails springSecurityUser = (UserDetails) authentication.getPrincipal();
                        return springSecurityUser.getUsername();
                    } else if (authentication.getPrincipal() instanceof String) {
                        return (String) authentication.getPrincipal();
                    }
                    return null;
                });
    }

    /**
     * Get the JWT of the current user.
     *
     * @return the JWT of the current user
     */
    public static Optional<String> getCurrentUserJWT() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(securityContext.getAuthentication())
                .filter(authentication -> authentication.getCredentials() instanceof String)
                .map(authentication -> (String) authentication.getCredentials());
    }

    /**
     * Check if a user is authenticated.
     *
     * @return true if the user is authenticated, false otherwise
     */
    public static boolean isAuthenticated() {
        return getCurrentUserLogin().isPresent();
    }

    /**
     * Check if the current user has any of the authorities.
     *
     * @param authorities the authorities to check
     * @return true if the current user has any of the authorities, false otherwise
     */
    public static boolean hasCurrentUserAnyOfAuthorities(String... authorities) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        return authentication != null &&
                authentication.getAuthorities().stream()
                        .anyMatch(grantedAuthority -> {
                            for (String authority : authorities) {
                                if (grantedAuthority.getAuthority().equals(authority)) {
                                    return true;
                                }
                            }
                            return false;
                        });
    }

    /**
     * Check if the current user has none of the authorities.
     *
     * @param authorities the authorities to check
     * @return true if the current user has none of the authorities, false otherwise
     */
    public static boolean hasCurrentUserNoneOfAuthorities(String... authorities) {
        return !hasCurrentUserAnyOfAuthorities(authorities);
    }

    /**
     * Check if the current user has a specific authority.
     *
     * @param authority the authority to check
     * @return true if the current user has the authority, false otherwise
     */
    public static boolean hasCurrentUserThisAuthority(String authority) {
        return hasCurrentUserAnyOfAuthorities(authority);
    }

    /**
     * Get the current user ID.
     *
     * @return the current user ID or null if not found
     */
    public static Long getCurrentUserId() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(securityContext.getAuthentication())
                .map(authentication -> {
                    if (authentication.getPrincipal() instanceof UserPrincipal) {
                        return ((UserPrincipal) authentication.getPrincipal()).getId();
                    }
                    return null;
                })
                .orElse(null);
    }

    /**
     * Get the current user.
     *
     * @return the current user or null if not found
     */
    public static User getCurrentUser() {
        SecurityContext securityContext = SecurityContextHolder.getContext();
        return Optional.ofNullable(securityContext.getAuthentication())
                .map(authentication -> {
                    if (authentication.getPrincipal() instanceof UserPrincipal) {
                        UserPrincipal userPrincipal = (UserPrincipal) authentication.getPrincipal();
                        User user = new User();
                        user.setId(userPrincipal.getId());
                        user.setUsername(userPrincipal.getUsername());
                        user.setEmail(userPrincipal.getEmail());
                        user.setRoles(userPrincipal.getAuthorities().stream()
                                .map(authority -> authority.getAuthority())
                                .collect(java.util.stream.Collectors.toSet()));
                        return user;
                    }
                    return null;
                })
                .orElse(null);
    }

    /**
     * Check if the current user is an admin.
     *
     * @return true if the current user is an admin, false otherwise
     */
    public static boolean isAdmin() {
        return hasCurrentUserThisAuthority(RoleName.ROLE_ADMIN.name());
    }

    /**
     * Check if the current user is the owner of a resource.
     *
     * @param ownerId the ID of the resource owner
     * @return true if the current user is the owner or an admin, false otherwise
     */
    public static boolean isOwnerOrAdmin(Long ownerId) {
        if (ownerId == null) {
            return false;
        }
        
        if (isAdmin()) {
            return true;
        }
        
        Long currentUserId = getCurrentUserId();
        return currentUserId != null && currentUserId.equals(ownerId);
    }
}
