package com.imreading.imreadingapi.config

import com.imreading.imreadingapi.utils.JwtHandler
import com.imreading.imreadingapi.utils.JwtSession
import org.springframework.mock.web.MockFilterChain
import org.springframework.mock.web.MockHttpServletRequest
import org.springframework.mock.web.MockHttpServletResponse
import java.util.UUID
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertNull

class JwtAuthFilterTest {

    private val jwt = JwtHandler("test-jwt-secret-that-is-at-least-32-chars", 60)
    private val filter = JwtAuthFilter(jwt)

    /** Runs the filter and returns the status plus whether the request reached the controller. */
    private fun run(method: String, path: String, authHeader: String? = null): Pair<Int, MockFilterChain> {
        val request = MockHttpServletRequest(method, path)
        authHeader?.let { request.addHeader("Authorization", it) }
        val response = MockHttpServletResponse()
        val chain = MockFilterChain()
        filter.doFilter(request, response, chain)
        return response.status to chain
    }

    @Test
    fun `login and sign up work without a token`() {
        assertNotNull(run("POST", "/api/user/login").second.request)
        assertNotNull(run("POST", "/api/user/create").second.request)
    }

    @Test
    fun `other endpoints are rejected without a token`() {
        val (status, chain) = run("GET", "/api/user/me")
        assertEquals(401, status)
        assertNull(chain.request)
        assertEquals(401, run("GET", "/api/user/login").first) // only POST is public
    }

    @Test
    fun `invalid token is rejected`() {
        assertEquals(401, run("GET", "/api/user/me", "Bearer not-a-real-token").first)
        assertEquals(401, run("GET", "/api/user/me", jwt.generateToken(UUID.randomUUID(), null)).first) // no "Bearer "
    }

    @Test
    fun `valid token passes and the session is available to the controller`() {
        val userId = UUID.randomUUID()
        val (status, chain) = run("GET", "/api/user/me", "Bearer ${jwt.generateToken(userId, "a@b.com")}")
        assertEquals(200, status)
        val session = chain.request!!.getAttribute(JwtAuthFilter.SESSION) as JwtSession
        assertEquals(userId, session.userId)
    }
}
