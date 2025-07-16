package com.half.chatvault.load

import io.gatling.javaapi.core.*
import io.gatling.javaapi.core.CoreDsl.*
import io.gatling.javaapi.http.HttpDsl.*
import java.time.Duration

class ApiGatlingSimulation : Simulation() {

    private val httpProtocol = http
        .baseUrl("http://localhost:8080")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json")
        .userAgentHeader("Gatling Performance Test")

    // Test data
    private val testUsers = listOf(
        mapOf("username" to "user1", "password" to "password1"),
        mapOf("username" to "user2", "password" to "password2"),
        mapOf("username" to "user3", "password" to "password3")
    )

    // Authentication scenario
    private val authScenario = scenario("Authentication")
        .feed(list(testUsers).random())
        .exec(
            http("Login")
                .post("/api/v1/auth/login")
                .body(StringBody("""{"username": "#{username}", "password": "#{password}"}"""))
                .check(status().`is`(200))
                .check(jsonPath("$.token").saveAs("authToken"))
        )
        .exec { session ->
            println("Token: ${session.getString("authToken")}")
            session
        }
        .exec(session -> {
            println("Session: $session")
            session
        })

    // Get current user profile scenario
    private val getProfileScenario = scenario("Get Profile")
        .exec(
            http("Get Current User")
                .get("/api/v1/users/me")
                .header("Authorization", "Bearer ${'$'}{authToken}")
                .check(status().`is`(200))
        )

    // Combined scenario with authentication and profile access
    private val combinedScenario = scenario("Combined Scenario")
        .feed(list(testUsers).random())
        .exec(
            http("Login")
                .post("/api/v1/auth/login")
                .body(StringBody("""{"username": "#{username}", "password": "#{password}"}"""))
                .check(status().`is`(200))
                .check(jsonPath("$.token").saveAs("authToken"))
        )
        .exec(
            http("Get Profile")
                .get("/api/v1/users/me")
                .header("Authorization", "Bearer ${'$'}{authToken}")
                .check(status().`is`(200))
        )

    init {
        setUp(
            // Ramp up 100 users over 30 seconds
            combinedScenario.injectOpen(
                nothingFor(Duration.ofSeconds(5)),
                rampUsers(100).during(Duration.ofSeconds(30))
            )
        ).protocols(httpProtocol)
            .assertions(
                // Global performance requirements
                global().responseTime().max().lt(1000),
                global().successfulRequests().percent().gt(95.0),
                // 95% of requests should be below 500ms
                forAll().responseTime().percentile4().lt(500)
            )
    }
}
