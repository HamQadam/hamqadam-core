package ir.hamqadam.core.features.workflow.repository

import ir.hamqadam.core.features.workflow.model.Project
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface ProjectRepository : JpaRepository<Project, UUID> {
    fun findAllByOwnerId(
        ownerId: UUID,
        pageable: Pageable,
    ): Page<Project> // TODO(page runs n+1, if no need count, use slice instead)
}
