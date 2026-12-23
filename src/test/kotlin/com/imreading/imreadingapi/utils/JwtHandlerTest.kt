package com.imreading.imreadingapi.utils

import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue

class JwtHandlerTest {

    private val secret = "test-jwt-secret-that-is-at-least-32-chars"
    private val jwt = JwtHandler(secret, 60)
    private val userId = UUID.randomUUID()

    @Test
    fun `generated token gives back the same user`() {
        val session = jwt.getSession(jwt.generateToken(userId, "reader@example.com"))
        assertNotNull(session)
        assertEquals(userId, session.userId)
        assertEquals("reader@example.com", session.email)
    }

    @Test
    fun `reads the token from a Bearer header`() {
        val token = jwt.generateToken(userId, null)
        assertEquals(userId, jwt.getSessionFromHeader("Bearer $token")?.userId)
        assertNull(jwt.getSessionFromHeader(token))
        assertNull(jwt.getSessionFromHeader(null))
    }

    @Test
    fun `tampered, foreign and garbage tokens are rejected`() {
        val token = jwt.generateToken(userId, null)
        assertFalse(jwt.isValid(token.dropLast(2) + "xx"))
        assertFalse(JwtHandler("another-secret-key-also-32-chars-long!!", 60).isValid(token))
        assertFalse(jwt.isValid("not-a-token"))
        assertFalse(jwt.isValid(""))
        assertTrue(jwt.isValid(token))
    }

    @Test
    fun `expired token is rejected`() {
        val expired = JwtHandler(secret, -1).generateToken(userId, null)
        assertNull(jwt.getSession(expired))
    }

    @Test
    fun `short secret is rejected`() {
        assertFailsWith<IllegalArgumentException> { JwtHandler("too-short", 60) }
    }
}
