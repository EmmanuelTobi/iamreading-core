package com.imreading.imreadingapi.models

import jakarta.persistence.*
import java.util.Date
import java.util.UUID

@Entity
@Table(name = "Users")
class Users(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "email")
    var email: String? = null,

    @Column(name = "password")
    var password: String? = null,

    @Column(name = "full_name")
    var fullName: String? = null,

    @Column(name = "created_at")
    var createdAt: Date? = null,

    @Column(name = "updated_at")
    var updatedAt: Date? = null,
)

data class UserDTO(
    val id: UUID?,
    val email: String?,
    val fullname: String?,
    val token: String?,
    val createdAt: Date?,
    val updatedAt: Date?
)

fun Users.toUserDTO(
    token: String? = null
): UserDTO {

    return UserDTO(
        id = id,
        email = email,
        fullname = fullName,
        createdAt = createdAt,
        token = token,
        updatedAt = updatedAt
    )

}

data class CreateUserRequest(
    val email: String?,
    val password: String?,
    val fullname: String?,
)

fun CreateUserRequest.toUsers(): Users = Users(
    email = email,
    password = password,
    fullName = fullname,
)
