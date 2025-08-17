package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Sprint
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SprintRepository : JpaRepository<Sprint, UUID>