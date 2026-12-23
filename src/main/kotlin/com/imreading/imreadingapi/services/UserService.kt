package com.imreading.imreadingapi.services

import com.imreading.imreadingapi.models.Users
import com.imreading.imreadingapi.repositories.UserRepository
import com.imreading.imreadingapi.utils.hashPassword
import com.imreading.imreadingapi.utils.verifyPassword
import org.springframework.http.HttpStatus
import org.springframework.stereotype.Service
import org.springframework.web.server.ResponseStatusException
import java.util.Date
import java.util.UUID

@Service
class UserService(
    private val userRepository: UserRepository,
) {

    fun getAllUsers(): List<Users> = userRepository.findAll()

    fun getUserById(id: UUID): Users =
        userRepository.findById(id).orElseThrow {
            ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found")
        }

    fun createUser(user: Users): Users {
        val email = user.email
        if (email.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required")
        }
        val password = user.password
        if (password.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required")
        }
        if (userRepository.existsByEmail(email)) {
            throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")
        }

        val now = Date()
        user.id = null // let the database assign the id
        user.createdAt = now
        user.updatedAt = now
        user.password = hashPassword(password)
        return userRepository.save(user)
    }

    fun loginUser(email: String?, password: String?): Users {

        if (email.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Email is required")
        }
        if (password.isNullOrBlank()) {
            throw ResponseStatusException(HttpStatus.BAD_REQUEST, "Password is required")
        }
        
        val existing = userRepository.findByEmail(email)
        val storedHash = existing?.password
        if (existing == null || storedHash == null || !verifyPassword(password, storedHash)) {
            throw ResponseStatusException(HttpStatus.UNAUTHORIZED, "Invalid email or password")
        }

        return existing
    }

    fun updateUser(id: UUID, updated: Users): Users {
        val existing = getUserById(id)
        updated.email?.let { email ->
            if (email != existing.email && userRepository.existsByEmail(email)) {
                throw ResponseStatusException(HttpStatus.CONFLICT, "Email already in use")
            }
            existing.email = email
        }
        updated.password?.takeIf { it.isNotBlank() }?.let { existing.password = hashPassword(it) }
        existing.updatedAt = Date()
        return userRepository.save(existing)
    }

    fun deleteUser(id: UUID) {
        if (!userRepository.existsById(id)) {
            throw ResponseStatusException(HttpStatus.NOT_FOUND, "User $id not found")
        }
        userRepository.deleteById(id)
    }
}
