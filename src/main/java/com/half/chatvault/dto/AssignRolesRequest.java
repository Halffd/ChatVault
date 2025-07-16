package com.half.chatvault.dto;

import com.half.chatvault.model.enums.RoleName;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
@Schema(description = "Request object for assigning roles to a user")
public class AssignRolesRequest {

    @NotNull(message = "User ID is required")
    @Schema(description = "ID of the user to assign roles to", example = "1", required = true)
    private Long userId;

    @NotEmpty(message = "At least one role must be specified")
    @ArraySchema(
        arraySchema = @Schema(description = "Set of role names to assign to the user"),
        schema = @Schema(implementation = RoleName.class, example = "ROLE_ADMIN")
    )
    private Set<RoleName> roleNames;

    @Schema(description = "If true, replaces all existing roles. If false, adds to existing roles.", 
             example = "true", 
             defaultValue = "true")
    private boolean replaceExisting = true;
}
