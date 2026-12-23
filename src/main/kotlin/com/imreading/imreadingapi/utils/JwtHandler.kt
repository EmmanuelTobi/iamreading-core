package com.imreading.imreadingapi.utils

import io.jsonwebtoken.JwtException
import io.jsonwebtoken.Jwts
import io.jsonwebtoken.security.Keys
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import java.util.Date
import java.util.UUID
import javax.crypto.SecretKey

data class JwtSession(
    val userId: UUID,
    val email: String?,
    val expiresAt: Date,
)


@Component
class JwtHandler(
    @Value($$"${app.jwt.secret}") secret: String,
    @Value($$"${app.jwt.expiration-minutes:60}") private val expirationMinutes: Long,
) {
    private val key: SecretKey

    init {
        require(secret.length >= 32) { "JWT_SECRET must be set and at least 32 characters long" }
        key = Keys.hmacShaKeyFor(secret.toByteArray())
    }

    fun generateToken(userId: UUID, email: String?): String {
        val now = Date()
        val expiresAt = Date(now.time + expirationMinutes * 60_000)
        return Jwts.builder()
            .subject(userId.toString())
            .claim(EMAIL_CLAIM, email)
            .issuedAt(now)
            .expiration(expiresAt)
            .signWith(key)
            .compact()
    }

    fun getSession(token: String): JwtSession? = try {
        val claims = Jwts.parser()
            .verifyWith(key)
            .build()
            .parseSignedClaims(token)
            .payload
            
        JwtSession(
            userId = UUID.fromString(claims.subject),
            email = claims.get(EMAIL_CLAIM, String::class.java),
            expiresAt = claims.expiration,
        )
    } catch (e: JwtException) {
        null
    } catch (e: IllegalArgumentException) {
        null
    }

    fun isValid(token: String): Boolean = getSession(token) != null

    fun getSessionFromHeader(authorizationHeader: String?): JwtSession? {
        if (authorizationHeader == null || !authorizationHeader.startsWith(BEARER_PREFIX)) return null
        return getSession(authorizationHeader.removePrefix(BEARER_PREFIX).trim())
    }

    private companion object {
        const val EMAIL_CLAIM = "email"
        const val BEARER_PREFIX = "Bearer "
    }
}
