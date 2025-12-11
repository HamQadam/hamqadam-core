package ir.hamqadam.core.features.workflow.model

import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.model.I18nString
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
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
    @Id
    val id: UUID = UUID.randomUUID(),


    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "project_id", nullable = false)
    val project: Project,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_user_id")
    var assignee: User? = null,

    @Column(columnDefinition = "TEXT")
    var description: String? = null,

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var title: I18nString,

    @Enumerated(EnumType.STRING)
    var status: TaskStatus = TaskStatus.TODO,  // TODO, IN_PROGRESS, REVIEW, DONE

    @Enumerated(EnumType.STRING)
    var priority: TaskPriority = TaskPriority.MEDIUM, // [NEW]

    // [NEW] For Kanban ordering (lexorank or simple integer)
    @Column(name = "order_index")
    var orderIndex: Int = 0,

    // [NEW] Simple tags stored as JSON array
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    var tags: MutableList<String> = mutableListOf(),

    // [NEW] Time tracking (in minutes)
    var estimatedMinutes: Int? = null,
    var loggedMinutes: Int = 0,

    // [NEW] Flag for "My Day" view
    var isFocusForToday: Boolean = false,


    var dueDate: Instant? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)

enum class TaskStatus { TODO, IN_PROGRESS, IN_REVIEW, DONE }
enum class TaskPriority { LOW, MEDIUM, HIGH, URGENT }