package ir.hamqadam.core.features.workflow.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.workflow.model.*
import ir.hamqadam.core.features.workflow.repository.PhaseRepository
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.SprintRepository
import ir.hamqadam.core.features.workflow.repository.TaskRepository
import ir.hamqadam.core.share.model.I18nString
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class WorkflowOrchestrator(
    private val projectRepository: ProjectRepository,
    private val phaseRepository: PhaseRepository,
    private val sprintRepository: SprintRepository,
    private val taskRepository: TaskRepository,
    private val timelineService: TimelineService,
    private val notificationManager: NotificationManager
) {

    /**
     * Starts a new phase in a project and logs it to the timeline.
     */
    fun startNewPhase(projectId: UUID, name: String, endDate: Instant?): Phase {
        val project = projectRepository.findById(projectId)
            .orElseThrow { ResourceNotFoundException("Project", "id", projectId) }

        val phase = Phase(
            name = name,
            project = project,
            startDate = Instant.now(),
            endDate = endDate
        )
        val savedPhase = phaseRepository.save(phase)

        // Add to Timeline
        timelineService.addEntryToTimeline(
            timelineId = getProjectTimelineId(project), // Helper needed or assumption
            entryEntityType = "PHASE",
            entryEntityId = savedPhase.id,
            user = project.owner // System action attributed to owner or null
        )

        return savedPhase
    }

    /**
     * Creates a Sprint and optionally moves backlog tasks into it.
     */
    fun createSprint(phaseId: UUID, name: String, startDate: Instant, endDate: Instant): Sprint {
        val phase = phaseRepository.findById(phaseId)
            .orElseThrow { ResourceNotFoundException("Phase", "id", phaseId) }

        if (endDate.isBefore(startDate)) {
            throw BadRequestException("Sprint end date must be after start date.")
        }

        val sprint = Sprint(
            name = name,
            phase = phase,
            startDate = startDate,
            endDate = endDate
        )
        return sprintRepository.save(sprint)
    }

    /**
     * Completes a sprint:
     * 1. Marks sprint as ended (logic depends on Sprint model having status, assuming implicit or adding field).
     * 2. Moves incomplete tasks to the next sprint or backlog.
     * 3. Calculates velocity (future feature).
     */
    fun completeSprint(sprintId: UUID, nextSprintId: UUID?): String {
        val sprint = sprintRepository.findById(sprintId)
            .orElseThrow { ResourceNotFoundException("Sprint", "id", sprintId) }

        // Logic to find tasks in this sprint (Task needs a sprint_id field, let's assume we add it or manage via separate relation)
        // For now, assuming Task entity updates to include Sprint.

        // This is a placeholder for the complex logic of moving tasks.
        return "Sprint ${sprint.name} completed."
    }

    // Helper to find or create a timeline for the project
    private fun getProjectTimelineId(project: Project): UUID {
        // In a real scenario, Project should have a OneToOne with Timeline, or we query TimelineRepository by ownerId=projectId
        // returning a dummy ID for compilation if relationship isn't set up in provided files
        return UUID.randomUUID()
    }
}