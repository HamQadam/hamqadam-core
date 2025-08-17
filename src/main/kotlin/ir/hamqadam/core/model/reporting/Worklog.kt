package ir.hamqadam.core.model.reporting

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Project
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.Table
import java.time.Instant
import java.time.LocalDate
import java.util.UUID

/**
 * Represents a work log entry submitted by a user for a specific day.
 */
@Entity
@Table(name = "work_logs")
class WorkLog(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    val user: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id") // Optional, can be null if it's a general report
    val project: Project?,

    @Column(columnDefinition = "TEXT", nullable = false)
    val content: String, // "امروز چه کاری انجام دادی؟"

    @Column(nullable = false)
    val logDate: LocalDate,

    val createdAt: Instant = Instant.now()
)