package com.imreading.imreadingapi.models

import jakarta.persistence.*
import java.util.Date
import java.util.UUID

@Entity
@Table(name = "Notes")
class Notes (
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "userId")
    var userId: UUID? = null,

    @Column(name = "bookId")
    var bookId: UUID? = null,

    @Column(name = "page")
    var page: Int? = null,

    @Column(name = "content")
    var content: String? = null,

    @Column(name = "createdAt")
    var createdAt: Date? = null,

    @Column(name = "updatedAt")
    var updatedAt: Date? = null,
)