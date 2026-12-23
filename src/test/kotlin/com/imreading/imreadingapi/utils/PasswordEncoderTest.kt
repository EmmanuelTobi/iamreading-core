package com.imreading.imreadingapi.utils

import kotlin.test.Test
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

class PasswordEncoderTest {

    @Test
    fun `hash is not the plain password and verifies correctly`() {
        val hash = hashPassword("secret123")
        assertNotEquals("secret123", hash)
        assertTrue(verifyPassword("secret123", hash))
        assertFalse(verifyPassword("wrong", hash))
    }

    @Test
    fun `same password hashes differently each time`() {
        assertNotEquals(hashPassword("secret123"), hashPassword("secret123"))
    }
}
