package ir.hamqadam.core.features.gamification.model

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

/**
 * Represents an achievable badge or medal that can be awarded to users.
 */
@Entity
@Table(name = "badges")
class Badge(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    val name: String,

    val description: String,
    val iconUrl: String
)