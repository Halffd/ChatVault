package com.half.chatvault.service;

import com.half.chatvault.exception.ResourceNotFoundException;
import com.half.chatvault.model.Role;
import com.half.chatvault.model.User;
import com.half.chatvault.model.enums.RoleName;
import com.half.chatvault.repository.RoleRepository;
import com.half.chatvault.repository.UserRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class RoleService {

    private final RoleRepository roleRepository;
    private final UserRepository userRepository;

    /**
     * Initialize default roles in the system
     */
    @Transactional
    public void initializeRoles() {
        for (RoleName roleName : RoleName.values()) {
            if (!roleRepository.existsByName(roleName)) {
                Role role = new Role(roleName);
                roleRepository.save(role);
            }
        }
    }

    /**
     * Get all roles
     */
    public List<Role> getAllRoles() {
        return roleRepository.findAll();
    }

    /**
     * Get role by name
     */
    public Role getRoleByName(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
    }

    /**
     * Assign roles to a user
     */
    @Transactional
    public User assignUserRoles(Long userId, Set<RoleName> roleNames) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));

        Set<Role> roles = roleRepository.findByNameIn(roleNames);
        if (roles.size() != roleNames.size()) {
            throw new ResourceNotFoundException("One or more roles not found");
        }

        // Clear existing roles and add new ones
        user.getRoles().clear();
        roles.forEach(user::addRole);
        
        return userRepository.save(user);
    }

    /**
     * Add a role to a user
     */
    @Transactional
    public User addRoleToUser(Long userId, RoleName roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
        
        user.addRole(role);
        return userRepository.save(user);
    }

    /**
     * Remove a role from a user
     */
    @Transactional
    public User removeRoleFromUser(Long userId, RoleName roleName) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        
        Role role = roleRepository.findByName(roleName)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", roleName));
        
        user.removeRole(role);
        return userRepository.save(user);
    }

    /**
     * Check if a user has a specific role
     */
    public boolean userHasRole(Long userId, RoleName roleName) {
        return roleRepository.findByName(roleName)
                .map(role -> role.getUsers().stream()
                        .anyMatch(user -> user.getId().equals(userId)))
                .orElse(false);
    }

    /**
     * Get all users with a specific role
     */
    public Set<User> getUsersByRole(RoleName roleName) {
        return roleRepository.findByName(roleName)
                .map(Role::getUsers)
                .orElse(new HashSet<>());
    }

    /**
     * Count users with a specific role
     */
    public long countUsersByRole(RoleName roleName) {
        return roleRepository.countUsersByRole(roleName);
    }
}
