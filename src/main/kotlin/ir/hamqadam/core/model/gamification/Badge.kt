package ir.hamqadam.core.model.gamification

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.util.UUID

/**
 * Represents an achievable badge or medal that can be awarded to users.
 */
@Entity
@Table(name = "badges")
class Badge(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    val name: String,

    val description: String,
    val iconUrl: String
)