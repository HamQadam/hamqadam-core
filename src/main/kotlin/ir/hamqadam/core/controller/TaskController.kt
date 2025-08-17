// main/kotlin/ir/hamqadam/core/controller/TaskController.kt
package ir.hamqadam.core.controller

import ir.hamqadam.core.controller.dto.common.ApiResponse
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.service.TaskService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import java.util.UUID

// A simple DTO for task creation
data class TaskCreationRequest(val title: I18nString, val projectId: UUID, val assigneeId: UUID?)

@RestController
@RequestMapping("/api/v1/tasks")
class TaskController(private val taskService: TaskService) {

    @PostMapping
    fun createTask(@RequestBody request: TaskCreationRequest): ResponseEntity<ApiResponse<*>> {
        val task = taskService.createTask(request.title, request.projectId, request.assigneeId)
        // In a real app, map to TaskResponseDTO
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(task))
    }

    @GetMapping("/{id}")
    fun getTaskById(@PathVariable id: UUID): ResponseEntity<ApiResponse<*>> {
        val task = taskService.findTaskById(id)
        return ResponseEntity.ok(ApiResponse.success(task))
    }
}