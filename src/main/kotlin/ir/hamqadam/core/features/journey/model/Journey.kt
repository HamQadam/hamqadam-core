package ir.hamqadam.core.features.journey.model

import ir.hamqadam.core.features.infrastructure.model.Infrastructure
import jakarta.persistence.*
import java.time.Instant
import java.util.*

@Entity
@Table(name = "journeys")
class Journey(
    @Id
    val id: UUID = UUID.randomUUID(),
    // A unique, URL-friendly handle for the journey (e.g., "my-data-science-path")
    @Column(nullable = false, unique = true)
    var handle: String,
    @Column(nullable = false)
    var name: String, // A display name for the journey
    @Column(length = 1024)
    var description: String? = null,
    // The defined path of the journey (e.g., Personal Growth, Product Creation)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var path: JourneyPath,
    // --- CORRECTED RELATIONSHIP ---
    @OneToOne(cascade = [CascadeType.ALL], fetch = FetchType.LAZY)
    @JoinColumn(name = "infrastructure_id", referencedColumnName = "id") // ✅ This side now OWNS the relationship
    var infrastructure: Infrastructure? = null,
    @OneToMany(mappedBy = "journey", cascade = [CascadeType.ALL], orphanRemoval = true, fetch = FetchType.EAGER)
    var members: MutableSet<JourneyMember> = mutableSetOf(),
    @OneToMany(mappedBy = "journey", cascade = [CascadeType.ALL], orphanRemoval = true)
    var invites: MutableSet<JourneyInvite> = mutableSetOf(),
    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
) {
    // Convenience method to keep both sides in sync
    fun linkInfrastructure(infrastructure: Infrastructure) {
        this.infrastructure = infrastructure
        infrastructure.journey = this
    }
}

// The path defines the overall theme or goal of the journey.
enum class JourneyPath {
    PERSONAL_GROWTH,
    DATA_ANALYSIS,
    PRODUCT_CREATION,
    BOOK_WRITING,
    DISCOVERY,
    PROBLEM_SOLVING,
}
