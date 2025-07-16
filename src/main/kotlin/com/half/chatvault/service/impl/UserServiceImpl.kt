package com.half.chatvault.service.impl

import com.half.chatvault.dto.UserDto
import com.half.chatvault.exception.ResourceAlreadyExistsException
import com.half.chatvault.exception.ResourceNotFoundException
import com.half.chatvault.mapper.UserMapper
import com.half.chatvault.model.Role
import com.half.chatvault.model.User
import com.half.chatvault.model.enums.RoleName
import com.half.chatvault.repository.RoleRepository
import com.half.chatvault.repository.UserRepository
import com.half.chatvault.security.SecurityUtils
import com.half.chatvault.service.UserService
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.Optional

@Service
@Transactional
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val roleRepository: RoleRepository,
    private val userMapper: UserMapper,
    private val passwordEncoder: PasswordEncoder
) : UserService {

    override fun findAll(pageable: Pageable): Page<UserDto> {
        return userRepository.findAll(pageable).map { userMapper.toDto(it) }
    }

    @Transactional(readOnly = true)
    override fun findById(id: Long): Optional<UserDto> {
        return userRepository.findById(id).map { userMapper.toDto(it) }
    }

    @Transactional(readOnly = true)
    override fun findByUsername(username: String): Optional<UserDto> {
        return userRepository.findByUsername(username).map { userMapper.toDto(it) }
    }

    override fun createUser(userDto: UserDto): UserDto {
        if (userRepository.existsByUsername(userDto.username)) {
            throw ResourceAlreadyExistsException("Username ${userDto.username} is already taken!")
        }

        if (userRepository.existsByEmail(userDto.email)) {
            throw ResourceAlreadyExistsException("Email ${userDto.email} is already in use!")
        }

        val user = userMapper.toEntity(userDto).apply {
            this.password = passwordEncoder.encode(userDto.password)
            val roles = mutableSetOf(roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow { ResourceNotFoundException("Role not found: USER") })
            this.roles = roles
        }

        val savedUser = userRepository.save(user)
        return userMapper.toDto(savedUser)
    }

    override fun updateUser(id: Long, userDto: UserDto): UserDto {
        val existingUser = userRepository.findById(id)
            .orElseThrow { ResourceNotFoundException("User not found with id: $id") }

        // Check if username is changed and already exists
        if (userDto.username != existingUser.username &&
            userRepository.existsByUsername(userDto.username)) {
            throw ResourceAlreadyExistsException("Username ${userDto.username} is already taken!")
        }

        // Check if email is changed and already exists
        if (userDto.email != existingUser.email &&
            userRepository.existsByEmail(userDto.email)) {
            throw ResourceAlreadyExistsException("Email ${userDto.email} is already in use!")
        }

        userMapper.updateUserFromDto(userDto, existingUser)

        // Update password if provided
        userDto.password?.takeIf { it.isNotBlank() }?.let {
            existingUser.setPassword(passwordEncoder.encode(it))
        }

        val savedUser = userRepository.save(existingUser)
        return userMapper.toDto(savedUser)
    }

    override fun deleteUser(id: Long) {
        if (!userRepository.existsById(id)) {
            throw ResourceNotFoundException("User not found with id: $id")
        }
        userRepository.deleteById(id)
    }

    @Transactional(readOnly = true)
    override fun getCurrentUser(): UserDto {
        val currentUsername = SecurityUtils.getCurrentUserLogin()
            .orElseThrow { IllegalStateException("Current user not found") }

        return userRepository.findByUsername(currentUsername)
            .map { userMapper.toDto(it) }
            .orElseThrow { ResourceNotFoundException("User not found with username: $currentUsername") }
    }

    override fun addRoleToUser(userId: Long, roleName: String): UserDto {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found with id: $userId") }

        val role = roleRepository.findByName(RoleName.valueOf(roleName))
            .orElseThrow { ResourceNotFoundException("Role not found: $roleName") }

        user.roles.add(role)

        val savedUser = userRepository.save(user)
        return userMapper.toDto(savedUser)
    }

    override fun removeRoleFromUser(userId: Long, roleName: String): UserDto {
        val user = userRepository.findById(userId)
            .orElseThrow { ResourceNotFoundException("User not found with id: $userId") }

        val role = roleRepository.findByName(RoleName.valueOf(roleName))
            .orElseThrow { ResourceNotFoundException("Role not found: $roleName") }

        user.getRoles().remove(role)

        val savedUser = userRepository.save(user)
        return userMapper.toDto(savedUser)
    }

    @Transactional(readOnly = true)
    override fun existsByUsername(username: String): Boolean {
        return userRepository.existsByUsername(username)
    }

    @Transactional(readOnly = true)
    override fun existsByEmail(email: String): Boolean {
        return userRepository.existsByEmail(email)
    }
}