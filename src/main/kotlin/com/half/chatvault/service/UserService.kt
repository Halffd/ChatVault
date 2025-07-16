package com.half.chatvault.service

import com.half.chatvault.dto.UserDto
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.*

interface UserService {
    fun findAll(pageable: Pageable): Page<UserDto>
    fun findById(id: Long): Optional<UserDto>
    fun findByUsername(username: String): Optional<UserDto>
    fun createUser(userDto: UserDto): UserDto
    fun updateUser(id: Long, userDto: UserDto): UserDto
    fun deleteUser(id: Long)
    fun getCurrentUser(): UserDto
    fun addRoleToUser(userId: Long, roleName: String): UserDto
    fun removeRoleFromUser(userId: Long, roleName: String): UserDto
    fun existsByUsername(username: String): Boolean
    fun existsByEmail(email: String): Boolean
}
