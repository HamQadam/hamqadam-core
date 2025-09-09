package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Project
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.domain.Page
import java.util.UUID

interface ProjectRepository : JpaRepository<Project, UUID> {
    fun findAllByOwnerId(ownerId: UUID, pageable: Pageable): Page<Project>
}