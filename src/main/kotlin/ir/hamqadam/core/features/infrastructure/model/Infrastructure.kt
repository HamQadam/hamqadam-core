package ir.hamqadam.core.features.infrastructure.model

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.journey.model.Journey
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "infrastructures")
class Infrastructure(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    var handle: String, // یک شناسه منحصر به فرد و قابل خواندن مانند 'my-awesome-project'

    @Column(nullable = false)
    var name: String,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var status: InfrastructureStatus = InfrastructureStatus.STOPPED,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    val owner: User,

    // --- CORRECTED RELATIONSHIP ---
    @OneToOne(mappedBy = "infrastructure", fetch = FetchType.LAZY) // ✅ This side now correctly points to the owner
    var journey: Journey? = null,

    @OneToMany(mappedBy = "infrastructure", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    var domains: MutableSet<Domain> = mutableSetOf(),

    @OneToMany(mappedBy = "infrastructure", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.LAZY)
    var repositories: MutableSet<GitRepository> = mutableSetOf(),

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    @Column(nullable = false)
    var updatedAt: Instant = Instant.now()
)

enum class InfrastructureStatus {
    PENDING, RUNNING, STOPPED, RESTARTING, FAILED, DELETED
}