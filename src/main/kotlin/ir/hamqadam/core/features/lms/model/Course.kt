/**
 * @file Course.kt
 * @version 1.0.3
 * @description Data model for a course or event. All ID references are now UUID and located in the 'lms' package.
 */
package ir.hamqadam.core.features.lms.model

import com.fasterxml.jackson.annotation.JsonIgnore
import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import org.hibernate.annotations.GenericGenerator
import org.springframework.data.annotation.CreatedDate
import org.springframework.data.annotation.LastModifiedDate
import java.time.LocalDateTime
import java.util.UUID

@Entity
@Table(name = "courses")
data class Course(
    @Id
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false, columnDefinition = "uuid")
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, length = 255)
    var title: String,

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    var path: CoursePath,

    @Column(columnDefinition = "TEXT", nullable = false)
    var introText: String,

    @Column(length = 255)
    var introVideoUrl: String? = null,

    @Column(length = 255)
    var posterUrl: String? = null,

    @Column(nullable = false, length = 255)
    var location: String,

    @Column(nullable = false)
    var dateTime: String,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instructor_id", nullable = false, columnDefinition = "uuid")
    @JsonIgnore
    var instructor: User,

    @CreatedDate
    @Column(updatable = false, nullable = false)
    var createdAt: LocalDateTime = LocalDateTime.now(),

    @LastModifiedDate
    @Column(nullable = false)
    var updatedAt: LocalDateTime = LocalDateTime.now()
)

enum class CoursePath {
    FRONTEND, BACKEND, ML, INFRA
}