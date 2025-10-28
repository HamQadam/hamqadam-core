/**
 * @file CourseRepository.kt
 * @version 1.0.0
 * @description JPA repository for Course entities. Provides methods for fetching courses.
 */
package ir.hamqadam.core.features.lms.repository

import ir.hamqadam.core.features.lms.model.Course
import ir.hamqadam.core.features.lms.model.CoursePath
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface CourseRepository : JpaRepository<Course, UUID> {
    fun findAllByPath(
        path: CoursePath,
        pageable: Pageable,
    ): Page<Course> // TODO(Slice)
}
