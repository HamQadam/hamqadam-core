package ir.hamqadam.core.features.reporting.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.reporting.dto.TeamPulseSubmissionRequest
import ir.hamqadam.core.features.reporting.dto.WorklogSubmissionRequest
import ir.hamqadam.core.features.reporting.model.TeamPulse
import ir.hamqadam.core.features.reporting.model.WorkLog
import ir.hamqadam.core.features.reporting.repository.TeamPulseRepository
import ir.hamqadam.core.features.reporting.repository.WorklogRepository
import ir.hamqadam.core.features.workflow.repository.ProjectRepository
import ir.hamqadam.core.features.workflow.repository.SprintRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class ReportingService(
    private val worklogRepository: WorklogRepository,
    private val teamPulseRepository: TeamPulseRepository,
    private val projectRepository: ProjectRepository,
    private val sprintRepository: SprintRepository, // Assuming this repository exists
) {
    /**
     * Submits a daily work log for a user.
     */
    fun submitWorklog(
        request: WorklogSubmissionRequest,
        user: User,
    ): WorkLog {
        val project =
            request.projectId?.let {
                projectRepository
                    .findById(it)
                    .orElseThrow { ResourceNotFoundException("Project", "id", it) }
            }

        return worklogRepository.save(
            WorkLog(
                user = user,
                project = project,
                content = request.content,
                logDate = request.logDate,
            ),
        )
    }

    /**
     * Submits a periodic team pulse feedback for a user.
     */
    fun submitTeamPulse(
        request: TeamPulseSubmissionRequest,
        user: User,
    ): TeamPulse {
        val sprint =
            request.sprintId?.let {
                sprintRepository
                    .findById(it)
                    .orElseThrow { ResourceNotFoundException("Sprint", "id", it) }
            }

        return teamPulseRepository.save(
            TeamPulse(
                user = user,
                sprint = sprint,
                satisfactionRating = request.satisfactionRating,
                usefulnessRating = request.usefulnessRating,
                workloadRating = request.workloadRating,
                comment = request.comment,
            ),
        )
    }
}