/**
 * @file CourseDtos.kt
 * @version 1.0.1
 * @description Data Transfer Objects (DTOs) for the Course module. IDs are now UUID and located in the 'lms' package.
 */
package ir.hamqadam.core.features.lms.dto

import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.lms.model.CoursePath
import java.util.*

// DTO for course creation form data from frontend
data class CourseSubmitDTO(
    val title: String,
    val coursePath: CoursePath,
    val introText: String,
    val location: String,
    val dateTime: String,
    val introVideoUrl: String? = null,
    val posterUrl: String? = null,
)

// DTO for course registration
data class CourseRegistrationDTO(
    val courseId: UUID,
)

// DTO for returning a list of courses
data class CourseListResponseDTO(
    val id: UUID,
    val title: String,
    val path: CoursePath,
    val introText: String,
    val location: String,
    val dateTime: String,
    val instructor: UserResponseDTO,
    val participantsCount: Int,
)

// DTO for detailed course view
data class CourseDetailResponseDTO(
    val id: UUID,
    val title: String,
    val path: CoursePath,
    val introText: String,
    val introVideoUrl: String? = null,
    val posterUrl: String? = null,
    val location: String,
    val dateTime: String,
    val instructor: UserResponseDTO,
    val participants: List<UserResponseDTO>,
)
