package com.imreading.imreadingapi.models

import jakarta.persistence.*
import java.util.Date
import java.util.UUID

@Entity
@Table(name = "Books")
class Books(
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(name = "id")
    var id: UUID? = null,

    @Column(name = "name")
    var name: String? = null,
    
    @Column(name = "userId")
    var userId: UUID? = null,

    @Column(name = "author")
    var author: String? = null,

    @Column(name = "isbn")
    var isbn: String? = null,

    @Column(name = "genre")
    var genre: String? = null,

    @Column(name = "price")
    var price: Double? = null,

    @Column(name = "coverImage")
    var coverImage: String? = null,

    @Column(name = "description")
    var description: String? = null,

    @Column(name = "createdAt")
    var createdAt: Date? = null,

    @Column(name = "updatedAt")
    var updatedAt: Date? = null,
)
