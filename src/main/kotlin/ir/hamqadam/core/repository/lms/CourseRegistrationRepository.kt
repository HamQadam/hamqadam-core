/**
 * @file CourseRegistrationRepository.kt
 * @version 1.0.0
 * @description JPA repository for CourseRegistration entities. Manages user sign-ups for courses.
 */
package ir.hamqadam.core.repository.content

import ir.hamqadam.core.model.lms.CourseRegistration
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface CourseRegistrationRepository : JpaRepository<CourseRegistration, UUID> {
    fun findByCourseId(courseId: UUID?): List<CourseRegistration>

    fun existsByCourseIdAndUserId(
        courseId: UUID,
        userId: UUID,
    ): Boolean

    fun countByCourseId(courseId: UUID): Int
}
