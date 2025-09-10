package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Task
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface  TaskRepository : JpaRepository<Task, UUID> {
    fun findAllByProject_Id(projectId: UUID): List<Task>
    fun findAllByProject_Id(projectId: UUID, pageable: Pageable): Page<Task>
    fun findAllByAssignee_Id(assigneeId: UUID, pageable: Pageable): Page<Task>
    fun findAllByAssignee_Id_AndProject_Id(assigneeId: UUID, projectId: UUID, pageable: Pageable): Page<Task>
}