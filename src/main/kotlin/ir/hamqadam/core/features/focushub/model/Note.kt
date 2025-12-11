package ir.hamqadam.core.features.focushub.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "personal_notes")
class Note(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    val owner: User,

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT")
    var content: String? = null,

    var color: String? = "#ffffff", // For UI coloring

    @Column(name = "cluster_name")
    var cluster: String = "Inbox", // e.g., "Ideas", "To-Do", "Doing"

    var orderIndex: Int = 0,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)