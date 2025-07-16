package com.half.chatvault.web

import com.half.chatvault.BaseIntegrationTest
import com.half.chatvault.model.User
import com.half.chatvault.repository.UserRepository
import com.half.chatvault.security.JwtTokenProvider
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc
import org.springframework.http.MediaType
import org.springframework.security.test.context.support.WithMockUser
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*

@AutoConfigureMockMvc
class WebLayerTest : BaseIntegrationTest() {

    @Autowired
    private lateinit var userRepository: UserRepository

    @Autowired
    private lateinit var jwtTokenProvider: JwtTokenProvider

    @Test
    @WithMockUser(roles = ["ADMIN"])
    fun `whenGetUsers_thenStatus200`() {
        // given
        val user = User(
            username = "testuser",
            email = "test@example.com",
            password = "password"
        )
        userRepository.save(user)

        // when & then
        mockMvc.perform(
            get("/api/users")
                .contentType(MediaType.APPLICATION_JSON)
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$[0].username").value(user.username))
    }

    @Test
    fun `whenUnauthorizedUser_thenStatus401`() {
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isUnauthorized)
    }

    @Test
    @WithMockUser
    fun `whenUserWithoutRole_thenStatus403`() {
        mockMvc.perform(get("/api/users"))
            .andExpect(status().isForbidden)
    }

    @Test
    fun `whenValidToken_thenReturnsUserInfo`() {
        // given
        val user = User(
            username = "testuser",
            email = "test@example.com",
            password = "password"
        )
        userRepository.save(user)
        
        val token = jwtTokenProvider.generateToken(user)

        // when & then
        mockMvc.perform(
            get("/api/users/me")
                .header("Authorization", "Bearer $token")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.username").value(user.username))
    }
}
