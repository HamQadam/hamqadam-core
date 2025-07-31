package ir.hamqadam.core.model.workflow

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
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
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * Represents a single task within a project.
 */
@Entity
@Table(name = "tasks")
class Task(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    val project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_user_id")
    var assignee: User? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var title: I18nString,

    @Enumerated(EnumType.STRING)
    var status: TaskStatus = TaskStatus.TODO,  // TODO, IN_PROGRESS, REVIEW, DONE
    var dueDate: Instant? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)

enum class TaskStatus { TODO, IN_PROGRESS, IN_REVIEW, DONE }
