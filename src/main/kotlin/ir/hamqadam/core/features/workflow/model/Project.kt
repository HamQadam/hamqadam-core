package ir.hamqadam.core.features.workflow.model

import ir.hamqadam.core.features.content.model.Post
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.model.I18nString
import jakarta.persistence.CascadeType
import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.EnumType
import jakarta.persistence.Enumerated
import jakarta.persistence.FetchType
import jakarta.persistence.Id
import jakarta.persistence.JoinColumn
import jakarta.persistence.ManyToOne
import jakarta.persistence.OneToOne
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "projects")
class Project(
    @Id
    val id: UUID = UUID.randomUUID(),

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    var name: I18nString,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    val owner: User,

    @OneToOne(fetch = FetchType.LAZY, cascade = [CascadeType.PERSIST])
    @JoinColumn(name = "descriptive_post_id", nullable = false)
    var descriptivePost: Post,

    @Enumerated(EnumType.STRING)
    var status: ProjectStatus = ProjectStatus.PLANNING, // PLANNING, ACTIVE, COMPLETED, ON_HOLD

    var logoUrl: String? = null,
    var colorCode: String? = null, // e.g. "#FF5733"
    var deadline: Instant? = null,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    var updatedAt: Instant = Instant.now()
)

enum class ProjectStatus { PLANNING, ACTIVE, COMPLETED, ON_HOLD, CANCELED }
