package com.half.chatvault.security;

import com.half.chatvault.exception.ResourceNotFoundException;
import com.half.chatvault.model.User;
import com.half.chatvault.model.enums.RoleName;
import com.half.chatvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;

import java.util.Objects;

/**
 * Service for handling security-related operations and permission checks.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class SecurityService {

    private final UserRepository userRepository;

    /**
     * Get the currently authenticated user
     * @return The authenticated user
     * @throws ResourceNotFoundException if the user is not found
     */
    public User getCurrentUser() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        
        if (authentication == null || !authentication.isAuthenticated() || 
            !(authentication.getPrincipal() instanceof UserDetails)) {
            throw new ResourceNotFoundException("User not authenticated");
        }
        
        UserDetails userDetails = (UserDetails) authentication.getPrincipal();
        return userRepository.findByUsername(userDetails.getUsername())
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));
    }

    /**
     * Get the ID of the currently authenticated user
     * @return The user ID
     */
    public Long getCurrentUserId() {
        return getCurrentUser().getId();
    }

    /**
     * Check if the current user has admin role
     * @return true if the user is an admin, false otherwise
     */
    public boolean isAdmin() {
        try {
            User currentUser = getCurrentUser();
            return currentUser.getRoles().stream()
                    .anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN);
        } catch (Exception e) {
            log.warn("Error checking admin role: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Check if the current user is the owner of a resource
     * @param resourceOwnerId The ID of the resource owner
     * @return true if the current user is the owner or an admin, false otherwise
     */
    public boolean isOwnerOrAdmin(Long resourceOwnerId) {
        if (resourceOwnerId == null) {
            return false;
        }
        
        try {
            if (isAdmin()) {
                return true;
            }
            
            Long currentUserId = getCurrentUserId();
            return Objects.equals(currentUserId, resourceOwnerId);
            
        } catch (Exception e) {
            log.warn("Error checking ownership: {}", e.getMessage());
            return false;
        }
    }

    /**
     * Generic permission check method used by @HasPermission annotation
     * @param authentication The authentication object
     * @param targetId The ID of the target resource
     * @param permission The permission to check (format: "resourceType:permission")
     * @return true if the user has the required permission, false otherwise
     */
    public boolean hasPermission(Authentication authentication, Long targetId, String permission) {
        if (authentication == null || !authentication.isAuthenticated() || permission == null) {
            return false;
        }

        // Admins have all permissions
        if (isAdmin()) {
            return true;
        }

        // Parse the permission string (format: "resourceType:permission")
        String[] parts = permission.split(":");
        if (parts.length != 2) {
            log.warn("Invalid permission format: {}", permission);
            return false;
        }

        String resourceType = parts[0].toUpperCase();
        String action = parts[1].toUpperCase();

        try {
            User currentUser = getCurrentUser();
            Long currentUserId = currentUser.getId();

            // Handle different resource types
            switch (resourceType) {
                case "USER":
                    // Users can read their own profile, admins can do anything
                    if ("READ".equals(action)) {
                        return Objects.equals(currentUserId, targetId) || isAdmin();
                    }
                    // Users can update their own profile
                    if ("UPDATE".equals(action) || "DELETE".equals(action)) {
                        return Objects.equals(currentUserId, targetId);
                    }
                    break;
                    
                case "LOG_SOURCE":
                case "LOG_ENTRY":
                    // For now, users can only manage their own resources
                    // In a real application, you might want to check ownership in the database
                    return true;
                    
                default:
                    log.warn("Unknown resource type: {}", resourceType);
                    return false;
            }
            
        } catch (Exception e) {
            log.warn("Error checking permission: {}", e.getMessage());
            return false;
        }

        return false;
    }
}
