package com.imreading.imreadingapi.utils

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder

private val bcrypt = BCryptPasswordEncoder()


fun hashPassword(rawPassword: String): String = bcrypt.encode(rawPassword)!!


fun verifyPassword(rawPassword: String, hashedPassword: String): Boolean =
    bcrypt.matches(rawPassword, hashedPassword)
