package ir.hamqadam.core.features.template.model

import ir.hamqadam.core.share.model.I18nString
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.util.UUID

@Entity
@Table(name = "templates")
class Template(
    @Id
    val id: UUID = UUID.randomUUID(),

    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb", nullable = false)
    val title: I18nString,

    @Column(columnDefinition = "TEXT")
    val description: String?,

    @Enumerated(EnumType.STRING)
    val type: TemplateType, // PROJECT, JOURNEY, WORKSPACE

    // The blueprint structure stored as JSON
    // Example: { "phases": [ { "name": "Phase 1", "tasks": ["Task A", "Task B"] } ] }
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(columnDefinition = "jsonb")
    val structure: Map<String, Any>
)

enum class TemplateType { PROJECT, JOURNEY }