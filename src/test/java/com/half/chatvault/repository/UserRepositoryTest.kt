package com.half.chatvault.repository

import com.half.chatvault.model.User
import org.assertj.core.api.Assertions.*
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest
import org.springframework.boot.test.autoconfigure.orm.jpa.TestEntityManager
import org.springframework.test.context.ActiveProfiles
import java.util.*

@DataJpaTest
@ActiveProfiles("test")
class UserRepositoryTest @Autowired constructor(
    val entityManager: TestEntityManager,
    val userRepository: UserRepository
) {

    @Test
    fun `whenFindByUsername_thenReturnUser`() {
        // given
        val username = "testuser"
        val user = User(
            username = username,
            email = "test@example.com",
            password = "password"
        )
        entityManager.persistAndFlush(user)

        // when
        val found = userRepository.findByUsername(username)

        // then
        assertThat(found).isPresent
        assertThat(found.get().username).isEqualTo(username)
    }

    @Test
    fun `whenFindByNonExistingUsername_thenReturnEmpty`() {
        // when
        val found = userRepository.findByUsername("nonexisting")

        // then
        assertThat(found).isEmpty()
    }

    @Test
    fun `whenFindByEmail_thenReturnUser`() {
        // given
        val email = "test@example.com"
        val user = User(
            username = "testuser",
            email = email,
            password = "password"
        )
        entityManager.persistAndFlush(user)

        // when
        val found = userRepository.findByEmail(email)

        // then
        assertThat(found).isPresent
        assertThat(found.get().email).isEqualTo(email)
    }

    @Test
    fun `whenExistsByUsername_thenReturnTrue`() {
        // given
        val username = "testuser"
        val user = User(
            username = username,
            email = "test@example.com",
            password = "password"
        )
        entityManager.persistAndFlush(user)

        // when
        val exists = userRepository.existsByUsername(username)

        // then
        assertThat(exists).isTrue()
    }

    @Test
    fun `whenExistsByEmail_thenReturnTrue`() {
        // given
        val email = "test@example.com"
        val user = User(
            username = "testuser",
            email = email,
            password = "password"
        )
        entityManager.persistAndFlush(user)

        // when
        val exists = userRepository.existsByEmail(email)

        // then
        assertThat(exists).isTrue()
    }
}
