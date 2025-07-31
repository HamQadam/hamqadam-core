package ir.hamqadam.core.model.workflow

import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.shared.I18nString
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "projects")
class Project(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var name: I18nString,

    @OneToOne(fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST])
    @JoinColumn(name = "descriptive_post_id", nullable = false)
    var descriptivePost: Post,

    @Enumerated(EnumType.STRING)
    var status: ProjectStatus = ProjectStatus.PLANNING, // PLANNING, ACTIVE, COMPLETED, ON_HOLD

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)

enum class ProjectStatus { PLANNING, ACTIVE, COMPLETED, ON_HOLD, CANCELED }
