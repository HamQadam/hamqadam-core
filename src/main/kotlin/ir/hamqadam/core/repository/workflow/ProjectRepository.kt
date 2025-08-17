package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Project
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ProjectRepository : JpaRepository<Project, UUID>