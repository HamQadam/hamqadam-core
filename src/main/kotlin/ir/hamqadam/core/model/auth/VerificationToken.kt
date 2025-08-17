package ir.hamqadam.core.model.auth

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a one-time token for account verification purposes (e.g., email confirmation).
 */
@Entity
@Table(name = "verification_tokens")
class VerificationToken(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    val token: String,

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(nullable = false, name = "user_id")
    val user: User,

    @Column(nullable = false)
    val expiryDate: Instant
)