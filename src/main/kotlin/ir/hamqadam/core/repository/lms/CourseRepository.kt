/**
 * @file CourseRepository.kt
 * @version 1.0.0
 * @description JPA repository for Course entities. Provides methods for fetching courses.
 */
package ir.hamqadam.core.repository.content

import ir.hamqadam.core.model.lms.Course
import ir.hamqadam.core.model.lms.CoursePath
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
