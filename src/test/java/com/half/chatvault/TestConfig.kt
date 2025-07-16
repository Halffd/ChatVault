package com.half.chatvault

import org.springframework.boot.test.context.TestConfiguration
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Profile
import org.springframework.data.redis.connection.RedisConnectionFactory
import org.springframework.data.redis.connection.lettuce.LettuceConnectionFactory
import org.testcontainers.containers.PostgreSQLContainer
import org.testcontainers.containers.RabbitMQContainer
import org.testcontainers.containers.RedisContainer
import org.testcontainers.utility.DockerImageName
import javax.sql.DataSource

@TestConfiguration
@Profile("test")
class TestConfig {

    companion object {
        private val postgres = PostgreSQLContainer("postgres:15-alpine")
            .withDatabaseName("testdb")
            .withUsername("test")
            .withPassword("test")
            .apply { start() }

        private val redis = RedisContainer(DockerImageName.parse("redis:7-alpine"))
            .apply { start() }

        private val rabbitmq = RabbitMQContainer("rabbitmq:3-management")
            .apply { start() }
    }

    @Bean
    fun dataSource(): DataSource {
        return postgres.createDataSource("").apply {
            url = "${postgres.jdbcUrl}&stringtype=unspecified"
        }
    }

    @Bean
    fun redisConnectionFactory(): RedisConnectionFactory {
        return LettuceConnectionFactory(redis.host, redis.firstMappedPort)
    }

    @Bean
    fun rabbitMqContainer(): RabbitMQContainer {
        return rabbitmq
    }
}
