package com.half.chatvault.repository;

import com.half.chatvault.model.Role;
import com.half.chatvault.model.enums.RoleName;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.Set;

@Repository
public interface RoleRepository extends JpaRepository<Role, Long> {
    
    /**
     * Find a role by its name
     * @param roleName The name of the role to find
     * @return An Optional containing the role if found
     */
    Optional<Role> findByName(RoleName roleName);
    
    /**
     * Check if a role with the given name exists
     * @param roleName The name of the role to check
     * @return true if the role exists, false otherwise
     */
    boolean existsByName(RoleName roleName);
    
    /**
     * Find all roles by their names
     * @param roleNames Set of role names to find
     * @return Set of roles that match the given names
     */
    Set<Role> findByNameIn(Set<RoleName> roleNames);
    
    /**
     * Count the number of users with a specific role
     * @param roleName The name of the role
     * @return The number of users with the specified role
     */
    long countUsersByRole(RoleName roleName);
    
    /**
     * Find roles by user ID
     * @param userId The ID of the user
     * @return Set of roles assigned to the user
     */
    Set<Role> findByUsers_Id(Long userId);
}
