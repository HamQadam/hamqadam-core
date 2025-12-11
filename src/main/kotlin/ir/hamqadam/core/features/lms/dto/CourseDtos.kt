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
    // Note: Creating modules usually happens after course creation via separate endpoints
    // or we can allow nested creation here. For simplicity, let's keep it basic creation first.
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

data class CourseModuleDTO(
    val id: UUID,
    val title: String,
    val orderIndex: Int,
    val lessons: List<CourseLessonDTO>
)

data class CourseLessonDTO(
    val id: UUID,
    val title: String,
    val durationMinutes: Int,
    val isFree: Boolean = false
)

// [NEW] Detailed structure for the course page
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

    // [NEW]
    val modules: List<CourseModuleDTO> = emptyList()
)
