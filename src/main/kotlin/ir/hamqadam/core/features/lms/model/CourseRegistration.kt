/**
 * @file CourseRegistration.kt
 * @version 1.0.3
 * @description Data model for a user's registration for a course. All ID references are now UUID and located in the 'lms' package.
 */
package ir.hamqadam.core.features.lms.model

import com.fasterxml.jackson.annotation.JsonIgnore
import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import org.hibernate.annotations.GenericGenerator
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.jpa.domain.support.AuditingEntityListener
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "course_registrations", uniqueConstraints = [
    UniqueConstraint(columnNames = ["course_id", "user_id"])
])
@EntityListeners(AuditingEntityListener::class)
data class CourseRegistration(
    @Id
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    val id: UUID? = UUID.randomUUID(),

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false, columnDefinition = "uuid")
    @JsonIgnore
    var course: Course,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false, columnDefinition = "uuid")
    @JsonIgnore
    var user: User,

    @CreatedDate
    @Column(updatable = false, nullable = false)
    var registeredAt: LocalDateTime = LocalDateTime.now()
)