package com.imreading.imreadingapi.config

import com.imreading.imreadingapi.utils.JwtHandler
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpMethod
import org.springframework.http.MediaType
import org.springframework.stereotype.Component
import org.springframework.web.filter.OncePerRequestFilter

@Component
class JwtAuthFilter(private val jwtHandler: JwtHandler) : OncePerRequestFilter() {

    override fun shouldNotFilter(request: HttpServletRequest): Boolean {
        if (request.method == HttpMethod.OPTIONS.name()) return true // CORS preflight
        val path = request.requestURI.removePrefix(request.contextPath)
        return (request.method to path) in PUBLIC_ENDPOINTS
    }

    override fun doFilterInternal(
        request: HttpServletRequest,
        response: HttpServletResponse,
        filterChain: FilterChain,
    ) {
        val session = jwtHandler.getSessionFromHeader(request.getHeader(HttpHeaders.AUTHORIZATION))
        if (session == null) {
            response.status = HttpServletResponse.SC_UNAUTHORIZED
            response.contentType = MediaType.APPLICATION_JSON_VALUE
            response.writer.write("""{"status":401,"error":"Unauthorized","message":"Missing or invalid token"}""")
            return
        }

        request.setAttribute(SESSION, session)
        filterChain.doFilter(request, response)
    }

    companion object {
        const val SESSION = "jwtSession"

        private val PUBLIC_ENDPOINTS = setOf(
            "POST" to "/api/user/login",
            "POST" to "/api/user/create",
        )
    }
}
