package com.half.chatvault.controller;

import com.half.chatvault.model.Role;
import com.half.chatvault.model.User;
import com.half.chatvault.model.enums.RoleName;
import com.half.chatvault.service.RoleService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Set;

@RestController
@RequestMapping("/api/roles")
@RequiredArgsConstructor
@Tag(name = "Roles", description = "APIs for managing user roles and permissions")
@SecurityRequirement(name = "bearerAuth")
public class RoleController {

    private final RoleService roleService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all roles", 
               description = "Retrieve a list of all available roles. Requires ADMIN role.")
    public ResponseEntity<List<Role>> getAllRoles() {
        return ResponseEntity.ok(roleService.getAllRoles());
    }

    @GetMapping("/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get role by name", 
               description = "Retrieve a specific role by its name. Requires ADMIN role.")
    public ResponseEntity<Role> getRoleByName(@PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.getRoleByName(roleName));
    }

    @GetMapping("/{roleName}/users")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get users by role", 
               description = "Retrieve all users with a specific role. Requires ADMIN role.")
    public ResponseEntity<Set<User>> getUsersByRole(@PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.getUsersByRole(roleName));
    }

    @PostMapping("/{userId}/assign")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Assign roles to user", 
               description = "Assign one or more roles to a user. Existing roles will be replaced. Requires ADMIN role.")
    public ResponseEntity<User> assignUserRoles(
            @PathVariable Long userId,
            @RequestBody Set<RoleName> roleNames) {
        return ResponseEntity.ok(roleService.assignUserRoles(userId, roleNames));
    }

    @PostMapping("/{userId}/add-role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add role to user", 
               description = "Add a single role to a user. Requires ADMIN role.")
    public ResponseEntity<User> addRoleToUser(
            @PathVariable Long userId,
            @PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.addRoleToUser(userId, roleName));
    }

    @DeleteMapping("/{userId}/remove-role/{roleName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove role from user", 
               description = "Remove a specific role from a user. Requires ADMIN role.")
    public ResponseEntity<User> removeRoleFromUser(
            @PathVariable Long userId,
            @PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.removeRoleFromUser(userId, roleName));
    }

    @GetMapping("/{userId}/has-role/{roleName}")
    @PreAuthorize("hasRole('ADMIN') or #userId == authentication.principal.id")
    @Operation(summary = "Check if user has role", 
               description = "Check if a specific user has a particular role. Users can check their own roles, admins can check any user's roles.")
    public ResponseEntity<Boolean> userHasRole(
            @PathVariable Long userId,
            @PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.userHasRole(userId, roleName));
    }

    @GetMapping("/{roleName}/count")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Count users with role", 
               description = "Get the count of users with a specific role. Requires ADMIN role.")
    public ResponseEntity<Long> countUsersByRole(@PathVariable RoleName roleName) {
        return ResponseEntity.ok(roleService.countUsersByRole(roleName));
    }
}
