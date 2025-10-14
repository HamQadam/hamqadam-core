package ir.hamqadam.core.features.lms.controller

import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.lms.dto.CourseDetailResponseDTO
import ir.hamqadam.core.features.lms.dto.CourseListResponseDTO
import ir.hamqadam.core.features.lms.dto.CourseRegistrationDTO
import ir.hamqadam.core.features.lms.dto.CourseSubmitDTO
import ir.hamqadam.core.features.lms.model.CoursePath
import ir.hamqadam.core.features.lms.service.CourseService
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.domain.Sort
import org.springframework.data.web.PageableDefault
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

/**
 * @file CourseController.kt
 * @version 1.0.1
 * @description REST controller for managing courses and user registrations.
 * All ID references are now UUID and located in the 'lms' package.
 */
@RestController
@RequestMapping("/api/v1/courses")
class CourseController(
    private val courseService: CourseService,
    private val userService: UserService,
) {

    @PostMapping("/submit")
    @PreAuthorize("isAuthenticated()") // Or a more specific role like hasAuthority('ROLE_INSTRUCTOR')
    fun submitCourse(
        @Valid @RequestBody courseDTO: CourseSubmitDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Any> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val createdCourse = courseService.submitCourse(courseDTO, user)
        return ResponseEntity.status(HttpStatus.CREATED).body(createdCourse)
    }

    @GetMapping
    fun getCourses(
        @RequestParam(required = false) path: CoursePath?,
        @PageableDefault(sort = ["createdAt"], direction = Sort.Direction.DESC) pageable: Pageable
    ): ResponseEntity<Page<CourseListResponseDTO>> {
        val courses = courseService.getCourses(path, pageable)
        return ResponseEntity.ok(courses)
    }

    @GetMapping("/{id}")
    fun getCourseDetails(@PathVariable id: UUID): ResponseEntity<CourseDetailResponseDTO> {
        val courseDetails = courseService.getCourseDetails(id)
        return if (courseDetails != null) {
            ResponseEntity.ok(courseDetails)
        } else {
            ResponseEntity.notFound().build()
        }
    }

    @PostMapping("/register")
    @PreAuthorize("isAuthenticated()")
    fun registerForCourse(
        @Valid @RequestBody courseRegistrationDTO: CourseRegistrationDTO,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Any> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        val registration = courseService.registerForCourse(courseRegistrationDTO.courseId, user)
        return ResponseEntity.ok(registration)
    }


    /**
     * Deregisters the authenticated user from a course.
     * @param courseId The UUID of the course.
     * @param userPrincipal The authenticated user's details.
     * @return A response entity indicating success.
     */
    @DeleteMapping("/{courseId}/register")
    @PreAuthorize("isAuthenticated()")
    fun deregisterForCourse(
        @PathVariable courseId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails
    ): ResponseEntity<Unit> {
        val user = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")
        courseService.deregisterForCourse(courseId, user)
        return ResponseEntity.noContent().build()
    }
}