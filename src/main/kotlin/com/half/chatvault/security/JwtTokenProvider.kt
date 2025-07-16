package com.half.chatvault.security

import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import io.jsonwebtoken.security.SignatureException
import io.jsonwebtoken.ExpiredJwtException
import io.jsonwebtoken.MalformedJwtException
import io.jsonwebtoken.UnsupportedJwtException
import io.jsonwebtoken.security.SecurityException
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken
import org.springframework.security.core.Authentication
import org.springframework.security.core.GrantedAuthority
import org.springframework.security.core.authority.SimpleGrantedAuthority
import org.springframework.security.core.userdetails.User
import org.springframework.stereotype.Component
import java.security.Key
import java.util.*
import java.util.stream.Collectors
import javax.crypto.SecretKey

@Component
class JwtTokenProvider(
    @Value("\${app.jwt.secret}")
    private val jwtSecret: String,
    @Value("\${app.jwt.expiration-ms}")
    private val jwtExpirationInMs: Long
) {
    private val logger = LoggerFactory.getLogger(javaClass)
    private val key: Key = Keys.hmacShaKeyFor(jwtSecret.toByteArray())

    fun generateToken(authentication: Authentication): String {
        val now = Date()
        val expiryDate = Date(now.time + jwtExpirationInMs)
        val authorities = authentication.authorities
            .joinToString(",") { it.authority }

        return Jwts.builder()
            .setSubject(authentication.name)
            .claim("auth", authorities)
            .setIssuedAt(now)
            .setExpiration(expiryDate)
            .signWith(key)
            .compact()
    }

    fun getUsernameFromJWT(token: String): String {
        val claims = Jwts.parser()
            .verifyWith(key as SecretKey)
            .build()
            .parseSignedClaims(token)
            .payload

        return claims.subject
    }

    fun getAuthentication(token: String): Authentication {
        val claims = Jwts.parser()
            .verifyWith(key as SecretKey)
            .build()
            .parseSignedClaims(token)
            .payload

        val authorities = (claims["auth"] as String).split(",")
            .map { it.trim() }
            .filter { it.isNotEmpty() }
            .map { SimpleGrantedAuthority(it) }
            .toList()

        val principal = User(claims.subject, "", authorities)

        return UsernamePasswordAuthenticationToken(principal, token, authorities)
    }

    fun validateToken(authToken: String): Boolean {
        return try {
            Jwts.parser()
                .verifyWith(key as SecretKey)
                .build()
                .parseSignedClaims(authToken)
            true
        } catch (ex: SignatureException) {
            logger.error("Invalid JWT signature")
            false
        } catch (ex: MalformedJwtException) {
            logger.error("Invalid JWT token")
            false
        } catch (ex: ExpiredJwtException) {
            logger.error("Expired JWT token")
            false
        } catch (ex: UnsupportedJwtException) {
            logger.error("Unsupported JWT token")
            false
        } catch (ex: IllegalArgumentException) {
            logger.error("JWT claims string is empty")
            false
        }
    }

    fun getJwtExpirationInMillis(): Long = jwtExpirationInMs
}
