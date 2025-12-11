package ir.hamqadam.core.features.template.service

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.template.model.Template
import ir.hamqadam.core.features.template.model.TemplateType
import ir.hamqadam.core.features.template.repository.TemplateRepository
import ir.hamqadam.core.features.workflow.dto.ProjectCreationRequest
import ir.hamqadam.core.features.workflow.model.Phase
import ir.hamqadam.core.features.workflow.model.Task
import ir.hamqadam.core.features.workflow.repository.PhaseRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import ir.hamqadam.core.features.workflow.service.ProjectService
import ir.hamqadam.core.share.model.I18nString
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class TemplateService(
    private val templateRepository: TemplateRepository,
    private val projectService: ProjectService,
    private val phaseRepository: PhaseRepository,
    private val taskRepository: TaskRepository,
    private val objectMapper: ObjectMapper
) {

    fun getTemplates(type: TemplateType): List<Template> = templateRepository.findAllByType(type)

    /**
     * Creates a full project from a template.
     */
    fun instantiateProject(templateId: UUID, owner: User, nameOverride: I18nString?): UUID {
        val template = templateRepository.findById(templateId)
            .orElseThrow { ResourceNotFoundException("Template", "id", templateId) }

        // 1. Create Base Project
        val projectName = nameOverride ?: template.title
        val project = projectService.createProject(
            ProjectCreationRequest(name = projectName, description = I18nString("", "", "")),
            owner
        )

        // 2. Parse Structure and Create Phases/Tasks
        val structure = template.structure
        val phasesList = structure["phases"] as? List<Map<String, Any>>

        phasesList?.forEach { phaseMap ->
            val phaseName = phaseMap["name"] as String
            val phase = phaseRepository.save(Phase(name = phaseName, project = project, startDate = null, endDate = null))

            val tasksList = phaseMap["tasks"] as? List<String>
            tasksList?.forEach { taskTitle ->
                taskRepository.save(Task(
                    project = project,
                    title = I18nString(taskTitle, taskTitle, taskTitle)
                ))
            }
        }

        return project.id
    }
}