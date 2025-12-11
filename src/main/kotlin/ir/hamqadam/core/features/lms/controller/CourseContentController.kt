package ir.hamqadam.core.features.lms.controller

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.lms.dto.CourseModuleDTO
import ir.hamqadam.core.features.lms.model.CourseLesson
import ir.hamqadam.core.features.lms.model.CourseModule
import ir.hamqadam.core.features.lms.repository.CourseRepository
import jakarta.persistence.EntityManager
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.transaction.annotation.Transactional
import org.springframework.web.bind.annotation.*
import java.util.UUID

@RestController
@RequestMapping("/api/v1/courses")
class CourseContentController(
    private val courseRepository: CourseRepository,
    private val entityManager: EntityManager // Using EM for nested saves shortcut, or creating new Repos
) {

    // --- Module Management ---

    @PostMapping("/{courseId}/modules")
    @PreAuthorize("isAuthenticated()") // Should check if user is instructor
    @Transactional
    fun addModule(
        @PathVariable courseId: UUID,
        @RequestBody request: Map<String, String> // { "title": "Intro" }
    ): ResponseEntity<ApiResponse<String>> {
        val course = courseRepository.findById(courseId)
            .orElseThrow { ResourceNotFoundException("Course", "id", courseId) }

        val module = CourseModule(
            course = course,
            title = request["title"] ?: "Untitled Module",
            orderIndex = 0 // Needs logic to find max order
        )
        entityManager.persist(module)

        return ResponseEntity.ok(ApiResponse.success("Module added"))
    }

    // --- Lesson Management ---

    @PostMapping("/modules/{moduleId}/lessons")
    @PreAuthorize("isAuthenticated()")
    @Transactional
    fun addLesson(
        @PathVariable moduleId: UUID,
        @RequestBody request: Map<String, Any> // { "title": "...", "duration": 10 }
    ): ResponseEntity<ApiResponse<String>> {
        val module = entityManager.find(CourseModule::class.java, moduleId)
            ?: throw ResourceNotFoundException("Module", "id", moduleId)

        val lesson = CourseLesson(
            module = module,
            title = request["title"] as String,
            durationMinutes = (request["duration"] as? Int) ?: 0,
            orderIndex = 0
        )
        entityManager.persist(lesson)

        return ResponseEntity.ok(ApiResponse.success("Lesson added"))
    }
}