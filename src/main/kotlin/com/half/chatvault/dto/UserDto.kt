package com.half.chatvault.dto

import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.LocalDateTime

@JsonInclude(JsonInclude.Include.NON_NULL)
data class UserDto(
    var id: Long? = null,
    
    @field:NotBlank(message = "Username is required")
    @field:Size(min = 3, max = 50, message = "Username must be between 3 and 50 characters")
    @field:Pattern(regexp = "^[a-zA-Z0-9_]+$", message = "Username can only contain letters, numbers, and underscores")
    @Schema(description = "Unique username", example = "johndoe")
    val username: String,
    
    @field:NotBlank(message = "Email is required")
    @field:Email(message = "Email should be valid")
    @Schema(description = "User's email address", example = "john.doe@example.com")
    val email: String,
    
    @field:Size(min = 8, message = "Password must be at least 8 characters long")
    @Schema(description = "Password (only used during create/update)", example = "securePassword123!")
    val password: String? = null,
    
    @Schema(description = "User's first name", example = "John")
    val firstName: String? = null,
    
    @Schema(description = "User's last name", example = "Doe")
    val lastName: String? = null,
    
    @Schema(description = "Whether the user account is enabled", example = "true")
    val enabled: Boolean = true,
    
    @Schema(description = "User roles")
    val roles: Set<String> = setOf("USER"),
    
    @Schema(description = "Date and time when the user was created", accessMode = Schema.AccessMode.READ_ONLY)
    val createdAt: LocalDateTime? = null,
    
    @Schema(description = "Date and time when the user was last updated", accessMode = Schema.AccessMode.READ_ONLY)
    val updatedAt: LocalDateTime? = null
)

data class LoginRequest(
    @field:NotBlank
    val username: String,
    
    @field:NotBlank
    val password: String
)

data class JwtResponse(
    val token: String,
    val type: String = "Bearer",
    val id: Long,
    val username: String,
    val email: String,
    val roles: Set<String>,
    val expiresIn: Long
)

data class ErrorResponse(
    val status: Int,
    val error: String,
    val message: String,
    val path: String,
    val timestamp: LocalDateTime = LocalDateTime.now()
)
