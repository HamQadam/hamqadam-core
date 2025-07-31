package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.project.ProjectCreationRequest
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Project
import java.util.UUID

interface ProjectService {
    fun createProject(request: ProjectCreationRequest, creator: User): Project

    /**
     * Finds a project by its unique identifier.
     * @param id The UUID of the project to find.
     * @return The Project entity.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if the project is not found.
     */
    fun findById(id: UUID): Project
}