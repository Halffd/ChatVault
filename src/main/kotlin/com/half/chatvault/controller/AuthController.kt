package com.half.chatvault.controller

import com.half.chatvault.dto.JwtResponse
import com.half.chatvault.dto.LoginRequest
import com.half.chatvault.security.JwtTokenProvider
import com.half.chatvault.service.UserService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.ResponseEntity
import org.springframework.security.authentication.AuthenticationManager
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.context.SecurityContextHolder
import org.springframework.web.bind.annotation.*

@RestController
@RequestMapping("/api/v1/auth")
@Tag(name = "Authentication", description = "Authentication API")
class AuthController(
    private val authenticationManager: AuthenticationManager,
    private val jwtTokenProvider: JwtTokenProvider,
    private val userService: UserService
) {

    @PostMapping("/login")
    @Operation(summary = "Authenticate user and get JWT token")
    fun authenticateUser(@Valid @RequestBody loginRequest: LoginRequest): ResponseEntity<JwtResponse> {
        val authentication: Authentication = authenticationManager.authenticate(
            UsernamePasswordAuthenticationToken(
                loginRequest.username,
                loginRequest.password
            )
        )

        SecurityContextHolder.getContext().authentication = authentication
        
        val userDetails = authentication.principal as org.springframework.security.core.userdetails.User
        val jwt = jwtTokenProvider.generateToken(authentication)
        val user = userService.findByUsername(loginRequest.username)
            .orElseThrow { RuntimeException("User not found with username: ${loginRequest.username}") }

        return ResponseEntity.ok(
            JwtResponse(
                token = jwt,
                id = user.id!!,
                username = user.username,
                email = user.email,
                roles = user.roles,
                expiresIn = jwtTokenProvider.getJwtExpirationInMillis()
            )
        )
    }

    @PostMapping("/refresh")
    @Operation(summary = "Refresh JWT token")
    fun refreshToken(
        @RequestHeader("Authorization") token: String
    ): ResponseEntity<JwtResponse> {
        val jwt = token.substring(7) // Remove "Bearer " prefix
        
        if (!jwtTokenProvider.validateToken(jwt)) {
            return ResponseEntity.badRequest().build()
        }

        val username = jwtTokenProvider.getUsernameFromJWT(jwt)
        val user = userService.findByUsername(username)
            .orElseThrow { RuntimeException("User not found with username: $username") }

        val authentication = jwtTokenProvider.getAuthentication(jwt)
        val newToken = jwtTokenProvider.generateToken(authentication)

        return ResponseEntity.ok(
            JwtResponse(
                token = newToken,
                id = user.id!!,
                username = user.username,
                email = user.email,
                roles = user.roles,
                expiresIn = jwtTokenProvider.getJwtExpirationInMillis()
            )
        )
    }

    @GetMapping("/me")
    @Operation(summary = "Get current user info")
    fun getCurrentUser(): ResponseEntity<Any> {
        return try {
            val user = userService.getCurrentUser()
            ResponseEntity.ok(user)
        } catch (e: Exception) {
            ResponseEntity.badRequest().body(mapOf("error" to e.message))
        }
    }
}
