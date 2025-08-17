package ir.hamqadam.core.model.workflow

import ir.hamqadam.core.model.shared.AuthorType
import ir.hamqadam.core.model.workflow.Project
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * Represents a concrete achievement or success obtained during a project.
 */
@Entity
@Table(name = "achievements")
class Achievement(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    val title: String,

    val description: String?,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    val project: Project,

    // The user or team credited with the achievement
    val achievedById: UUID,
    @Enumerated(EnumType.STRING)
    val achievedByType: AuthorType, // USER or TEAM

    val achievedAt: Instant = Instant.now()
)