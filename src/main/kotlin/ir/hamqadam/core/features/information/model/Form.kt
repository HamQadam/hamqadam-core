package ir.hamqadam.core.features.information.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

/**
 * Defines the structure of a dynamic form.
 * @param formKey A unique machine-readable identifier (e.g., "hamaqaz-registration").
 * @param title A human-readable title for the form.
 */
@Entity
@Table(name = "forms")
class Form(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(unique = true, nullable = false)
    var formKey: String,

    @Column(nullable = false)
    var title: String,

    var description: String? = null
)

/**
 * Stores a single submission for a dynamic form.
 * @param formData The actual submitted data, stored as a flexible JSONB field.
 */
@Entity
@Table(name = "form_submissions")
class FormSubmission(
    @Id
    val id: UUID = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "form_id", nullable = false)
    val form: Form,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id") // Can be null for anonymous submissions
    val user: User?,

    @JdbcTypeCode(SqlTypes.JSON) // <-- این انوتیشن به Hibernate می‌گوید این فیلد از نوع JSON است
    @Column(columnDefinition = "jsonb")
    var formData: Map<String, Any>, // Storing serialized JSON

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now()
)