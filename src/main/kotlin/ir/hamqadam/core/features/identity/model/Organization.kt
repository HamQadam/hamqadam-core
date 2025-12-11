package ir.hamqadam.core.features.identity.model

import ir.hamqadam.core.share.model.I18nString
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * Represents a top-level Organization.
 * An Organization can contain multiple Teams and Projects.
 */
@Entity
@Table(name = "organizations")
class Organization(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    var handle: String,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var name: I18nString,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    var owner: User,

    var logoUrl: String? = null,

    // Defines the hierarchy: One Organization -> Many Teams
    @OneToMany(mappedBy = "organization", cascade = [CascadeType.ALL], orphanRemoval = true)
    var teams: MutableSet<Team> = mutableSetOf(),

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
) {
    // Helper to add a team to the organization
    fun addTeam(team: Team) {
        teams.add(team)
        team.organization = this
    }
}