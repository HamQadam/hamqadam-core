package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Task
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TaskRepository : JpaRepository<Task, UUID>