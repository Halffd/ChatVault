package com.half.chatvault.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.half.chatvault.model.Role;
import com.half.chatvault.model.enums.RoleName;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Set;
import java.util.stream.Collectors;

@Data
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Role data transfer object")
public class RoleDto {

    @Schema(description = "Role ID", example = "1", accessMode = Schema.AccessMode.READ_ONLY)
    private Long id;

    @NotNull(message = "Role name is required")
    @Schema(description = "Name of the role", example = "ROLE_ADMIN", required = true)
    private RoleName name;

    @Schema(description = "Description of the role", example = "Administrator with full access")
    private String description;

    @Schema(description = "Set of user IDs having this role", accessMode = Schema.AccessMode.READ_ONLY)
    private Set<Long> userIds;

    /**
     * Converts a Role entity to RoleDto
     */
    public static RoleDto fromEntity(Role role) {
        if (role == null) {
            return null;
        }
        
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        
        // Only include user IDs if users are loaded
        if (role.getUsers() != null) {
            dto.setUserIds(role.getUsers().stream()
                    .map(user -> user.getId())
                    .collect(Collectors.toSet()));
        }
        
        return dto;
    }

    /**
     * Converts this DTO to a Role entity
     */
    public Role toEntity() {
        Role role = new Role();
        role.setId(this.id);
        role.setName(this.name);
        // Note: We don't set users here to avoid circular references
        return role;
    }

    /**
     * Creates a RoleDto with only the ID and name
     */
    public static RoleDto simple(Role role) {
        if (role == null) {
            return null;
        }
        RoleDto dto = new RoleDto();
        dto.setId(role.getId());
        dto.setName(role.getName());
        return dto;
    }
}
