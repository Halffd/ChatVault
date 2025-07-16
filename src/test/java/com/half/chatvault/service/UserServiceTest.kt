package com.half.chatvault.service

import com.half.chatvault.BaseIntegrationTest
import com.half.chatvault.exception.ResourceAlreadyExistsException
import com.half.chatvault.model.User
import com.half.chatvault.model.enums.RoleName
import com.half.chatvault.repository.UserRepository
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.mock.mockito.MockBean
import org.springframework.security.crypto.password.PasswordEncoder
import java.util.*

@SpringBootTest
class UserServiceTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var userService: UserService

    @MockBean
    private lateinit var userRepository: UserRepository

    @MockBean
    private lateinit var passwordEncoder: PasswordEncoder

    private val testUser = User(
        id = 1L,
        username = "testuser",
        email = "test@example.com",
        password = "encodedPassword"
    )

    @BeforeEach
    fun setUp() {
        // Common mock setup
        whenever(passwordEncoder.encode(any())).thenReturn("encodedPassword")
    }

    @Test
    fun `whenCreateUser_thenUserIsSaved`() {
        // given
        val userDto = testUser.toDto()
        whenever(userRepository.existsByUsername(any())).thenReturn(false)
        whenever(userRepository.existsByEmail(any())).thenReturn(false)
        whenever(userRepository.save(any())).thenReturn(testUser)

        // when
        val result = userService.createUser(userDto)

        // then
        assertThat(result).isNotNull
        assertThat(result.username).isEqualTo(testUser.username)
        verify(userRepository, times(1)).save(any())
    }

    @Test
    fun `whenCreateUserWithExistingUsername_thenThrowException`() {
        // given
        val userDto = testUser.toDto()
        whenever(userRepository.existsByUsername(any())).thenReturn(true)

        // when & then
        assertThatThrownBy { userService.createUser(userDto) }
            .isInstanceOf(ResourceAlreadyExistsException::class.java)
            .hasMessageContaining("Username")
    }

    @Test
    fun `whenFindById_thenReturnUser`() {
        // given
        val userId = 1L
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(testUser))

        // when
        val result = userService.findById(userId)

        // then
        assertThat(result).isPresent
        assertThat(result.get().username).isEqualTo(testUser.username)
    }

    @Test
    fun `whenFindByNonExistingId_thenReturnEmpty`() {
        // given
        val userId = 999L
        whenever(userRepository.findById(userId)).thenReturn(Optional.empty())

        // when
        val result = userService.findById(userId)

        // then
        assertThat(result).isEmpty()
    }

    @Test
    fun `whenDeleteUser_thenUserIsDeleted`() {
        // given
        val userId = 1L
        testUser.roles = mutableSetOf(RoleName.ROLE_USER)
        whenever(userRepository.findById(userId)).thenReturn(Optional.of(testUser))
        doNothing().`when`(userRepository).delete(any())

        // when
        userService.deleteUser(userId)

        // then
        verify(userRepository, times(1)).delete(any())
    }

    private fun User.toDto() = com.half.chatvault.dto.UserDto(
        id = id,
        username = username,
        email = email,
        password = password,
        roles = roles.map { it.name }.toSet()
    )
}
