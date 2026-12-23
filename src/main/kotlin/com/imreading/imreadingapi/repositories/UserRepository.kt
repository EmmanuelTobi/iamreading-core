package com.imreading.imreadingapi.repositories

import com.imreading.imreadingapi.models.Users
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserRepository : JpaRepository<Users, UUID> {
    fun findByEmail(email: String): Users?
    fun existsByEmail(email: String): Boolean
}
