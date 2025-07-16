package com.half.chatvault.controller

import com.half.chatvault.dto.UserDto
import com.half.chatvault.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.web.bind.annotation.*
import java.net.URI

@RestController
@RequestMapping("/api/v1/users")
@SecurityRequirement(name = "bearerAuth")
class UserController(
    private val userService: UserService
) {

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get all users with pagination")
    fun getAllUsers(pageable: Pageable): ResponseEntity<Page<UserDto>> {
        return ResponseEntity.ok(userService.findAll(pageable))
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @Operation(summary = "Get user by ID")
    fun getUserById(@PathVariable id: Long): ResponseEntity<UserDto> {
        return userService.findById(id)
            .map { ResponseEntity.ok(it) }
            .orElse(ResponseEntity.notFound().build())
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Create a new user")
    fun createUser(@Valid @RequestBody userDto: UserDto): ResponseEntity<UserDto> {
        val createdUser = userService.createUser(userDto)
        return ResponseEntity
            .created(URI.create("/api/v1/users/${createdUser.id}"))
            .body(createdUser)
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @Operation(summary = "Update an existing user")
    fun updateUser(
        @PathVariable id: Long,
        @Valid @RequestBody userDto: UserDto
    ): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.updateUser(id, userDto))
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @PreAuthorize("hasRole('ADMIN') or #id == authentication.principal.id")
    @Operation(summary = "Delete a user")
    fun deleteUser(@PathVariable id: Long): ResponseEntity<Void> {
        userService.deleteUser(id)
        return ResponseEntity.noContent().build()
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user profile")
    fun getCurrentUser(@RequestHeader("Authorization") token: String): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.getCurrentUser())
    }

    @PostMapping("/{id}/roles/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Add role to user")
    fun addRoleToUser(
        @PathVariable id: Long,
        @PathVariable role: String
    ): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.addRoleToUser(id, role))
    }

    @DeleteMapping("/{id}/roles/{role}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Remove role from user")
    fun removeRoleFromUser(
        @PathVariable id: Long,
        @PathVariable role: String
    ): ResponseEntity<UserDto> {
        return ResponseEntity.ok(userService.removeRoleFromUser(id, role))
    }
}
