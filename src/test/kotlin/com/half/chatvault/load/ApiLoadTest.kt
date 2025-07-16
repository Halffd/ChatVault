package com.half.chatvault.load

import io.gatling.javaapi.core.*
import io.gatling.javaapi.core.CoreDsl.*
import io.gatling.javaapi.http.HttpDsl.*
import java.time.Duration

class ApiLoadTest : Simulation() {

    private val httpProtocol = http
        .baseUrl("http://localhost:8080")
        .acceptHeader("application/json")
        .contentTypeHeader("application/json")
        .userAgentHeader("Gatling Performance Test")

    private val authHeader = "Bearer ${generateTestToken()}"

    private val scn = scenario("API Load Test")
        .exec("Get Public Endpoint") {
            exec(
                http("Get Public Info")
                    .get("/api/public/info")
                    .check(status().`is`(200))
            )
        }
        .pause(1)
        .exec("Authenticated Request") {
            exec(
                http("Get User Profile")
                    .get("/api/users/me")
                    .header("Authorization", authHeader)
                    .check(status().`is`(200))
            )
        }

    init {
        setUp(
            scn.injectOpen(
                nothingFor(Duration.ofSeconds(5)),
                rampUsers(100).during(Duration.ofSeconds(10)),
                constantUsersPerSec(50).during(Duration.ofSeconds(30)),
                rampUsersPerSec(50).to(200).during(Duration.ofSeconds(30)),
                constantUsersPerSec(200).during(Duration.ofSeconds(60)),
                rampUsersPerSec(200).to(50).during(Duration.ofSeconds(10))
            )
        ).protocols(httpProtocol)
            .assertions(
                global().responseTime().max().lt(1000),
                global().successfulRequests().percent().gt(95.0),
                forAll().responseTime().percentile4().lt(500)
            )
    }

    private fun generateTestToken(): String {
        // In a real scenario, you would generate a valid JWT token here
        // or use a pre-generated one for testing
        return "test-jwt-token"
    }
}
