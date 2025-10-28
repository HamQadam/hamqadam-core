package ir.hamqadam.core.features.lms.service

import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.lms.dto.CourseDetailResponseDTO
import ir.hamqadam.core.features.lms.dto.CourseListResponseDTO
import ir.hamqadam.core.features.lms.dto.CourseSubmitDTO
import ir.hamqadam.core.features.lms.model.Course
import ir.hamqadam.core.features.lms.model.CoursePath
import ir.hamqadam.core.features.lms.model.CourseRegistration
import ir.hamqadam.core.features.lms.repository.CourseRegistrationRepository
import ir.hamqadam.core.features.lms.repository.CourseRepository
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.repository.findByIdOrNull
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * @file CourseService.kt
 * @version 1.0.3
 * @description Service layer for managing courses and user registrations.
 * All ID references are now UUID. Located in the 'lms' package.
 */
@Service
@Transactional(readOnly = true)
class CourseService(
    private val courseRepository: CourseRepository,
    private val courseRegistrationRepository: CourseRegistrationRepository,
) {
    @Transactional
    fun submitCourse(
        courseDTO: CourseSubmitDTO,
        instructor: User,
    ): Course =
        courseRepository.save(
            Course(
                title = courseDTO.title,
                path = courseDTO.coursePath,
                introText = courseDTO.introText,
                location = courseDTO.location,
                dateTime = courseDTO.dateTime,
                introVideoUrl = courseDTO.introVideoUrl,
                posterUrl = courseDTO.posterUrl,
                instructor = instructor,
            ),
        )

    @Transactional(readOnly = true)
    fun getCourses(
        path: CoursePath?,
        pageable: Pageable,
    ): Page<CourseListResponseDTO> =
        (path?.let { courseRepository.findAllByPath(it, pageable) } ?: courseRepository.findAll(pageable))
            .map { course ->
                course.run {
                    CourseListResponseDTO(
                        id = id,
                        title = title,
                        path = this.path,
                        introText = introText,
                        location = location,
                        dateTime = dateTime,
                        instructor =
                            UserResponseDTO(instructor),
                        participantsCount = courseRegistrationRepository.countByCourseId(id),
                    )
                }
            }

    @Transactional(readOnly = true)
    fun getCourseDetails(id: UUID): CourseDetailResponseDTO? {
        val course = courseRepository.findByIdOrNull(id)
        val participants =
            courseRegistrationRepository
                .findByCourseId(id)
                .map { it.user }
                .map { UserResponseDTO(it) }

        return CourseDetailResponseDTO(
            id = course?.id!!,
            title = course.title,
            path = course.path,
            introText = course.introText,
            introVideoUrl = course.introVideoUrl,
            posterUrl = course.posterUrl,
            location = course.location,
            dateTime = course.dateTime,
            instructor = UserResponseDTO(course.instructor),
            participants = participants,
        )
    }

    @Transactional
    fun registerForCourse(
        courseId: UUID,
        user: User,
    ): CourseRegistration {
        val course =
            courseRepository.findByIdOrNull(courseId)
                ?: throw IllegalArgumentException("Course with ID $courseId not found")

        if (courseRegistrationRepository.existsByCourseIdAndUserId(courseId, user.id)) {
            throw IllegalStateException("User is already registered for this course")
        }

        val registration =
            CourseRegistration(
                course = course,
                user = user,
            )
        return courseRegistrationRepository.save(registration)
    }

    /**
     * Deregisters a user from a course.
     * @param courseId The ID of the course.
     * @param user The user to deregister.
     */
    @Transactional
    fun deregisterForCourse(
        courseId: UUID,
        user: User,
    ) = courseRegistrationRepository.delete(
        courseRegistrationRepository
            .findByCourseId(courseId)
            .firstOrNull { it.user.id == user.id }
            ?: throw IllegalStateException("User is not registered for this course"),
    )
}