package br.com.cnbsdiary.game

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate

@Entity
@Table(name = "games")
class Game(
    @Id
    val id: Long,

    @Column(nullable = false)
    var name: String,

    @Column(name = "background_image")
    var backgroundImage: String? = null,

    var released: LocalDate? = null,

    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(name = "updated_at", nullable = false)
    var updatedAt: Instant = Instant.now()
)
