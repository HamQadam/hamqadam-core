/**
 * @file CourseService.kt
 * @version 1.0.3
 * @description Service layer for managing courses and user registrations.
 * All ID references are now UUID. Located in the 'lms' package.
 */
package ir.hamqadam.core.service.lms

import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.dto.lms.*
import ir.hamqadam.core.model.lms.Course
import ir.hamqadam.core.model.lms.CoursePath
import ir.hamqadam.core.model.lms.CourseRegistration
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.content.CourseRegistrationRepository
import ir.hamqadam.core.repository.content.CourseRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class CourseService(
    private val courseRepository: CourseRepository,
    private val courseRegistrationRepository: CourseRegistrationRepository
) {
    @Transactional
    fun submitCourse(courseDTO: CourseSubmitDTO, instructor: User): Course {
        val newCourse = Course(
            title = courseDTO.title,
            path = courseDTO.coursePath,
            introText = courseDTO.introText,
            location = courseDTO.location,
            dateTime = courseDTO.dateTime,
            introVideoUrl = courseDTO.introVideoUrl,
            posterUrl = courseDTO.posterUrl,
            instructor = instructor
        )
        return courseRepository.save(newCourse)
    }

    fun getCourses(path: CoursePath?, pageable: Pageable): Page<CourseListResponseDTO> {
        val coursesPage = if (path != null) {
            courseRepository.findAllByPath(path, pageable)
        } else {
            courseRepository.findAll(pageable)
        }
        return coursesPage.map { course ->
            val participantsCount = courseRegistrationRepository.findByCourseId(course.id!!).size
            CourseListResponseDTO(
                id = course.id!!,
                title = course.title,
                path = course.path,
                introText = course.introText,
                location = course.location,
                dateTime = course.dateTime,
                instructor = mapUserToUserResponseDTO(course.instructor),
                participantsCount = participantsCount
            )
        }
    }

    fun getCourseDetails(id: UUID): CourseDetailResponseDTO? {
        val course = courseRepository.findByIdOrNull(id) ?: return null
        val participants = courseRegistrationRepository.findByCourseId(id)
            .map { it.user }
            .map { mapUserToUserResponseDTO(it) }

        return CourseDetailResponseDTO(
            id = course.id!!,
            title = course.title,
            path = course.path,
            introText = course.introText,
            introVideoUrl = course.introVideoUrl,
            posterUrl = course.posterUrl,
            location = course.location,
            dateTime = course.dateTime,
            instructor = mapUserToUserResponseDTO(course.instructor),
            participants = participants
        )
    }

    @Transactional
    fun registerForCourse(courseId: UUID, user: User): CourseRegistration {
        val course = courseRepository.findByIdOrNull(courseId)
            ?: throw IllegalArgumentException("Course with ID $courseId not found")

        if (courseRegistrationRepository.existsByCourseIdAndUserId(courseId, user.id!!)) {
            throw IllegalStateException("User is already registered for this course")
        }

        val registration = CourseRegistration(
            course = course,
            user = user
        )
        return courseRegistrationRepository.save(registration)
    }

    /**
     * Deregisters a user from a course.
     * @param courseId The ID of the course.
     * @param user The user to deregister.
     */
    @Transactional
    fun deregisterForCourse(courseId: UUID, user: User) {
        val registration = courseRegistrationRepository.findByCourseId(courseId)
            .firstOrNull { it.user.id == user.id }
            ?: throw IllegalStateException("User is not registered for this course")

        courseRegistrationRepository.delete(registration)
    }

    private fun mapUserToUserResponseDTO(user: User): UserResponseDTO {
        return UserResponseDTO(user)
    }
}