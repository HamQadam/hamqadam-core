package ir.hamqadam.core.service.reporting

import ir.hamqadam.core.dto.reporting.TeamPulseSubmissionRequest
import ir.hamqadam.core.dto.reporting.WorklogSubmissionRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.reporting.TeamPulse
import ir.hamqadam.core.model.reporting.WorkLog
import ir.hamqadam.core.repository.reporting.TeamPulseRepository
import ir.hamqadam.core.repository.reporting.WorklogRepository
import ir.hamqadam.core.repository.workflow.ProjectRepository
import ir.hamqadam.core.repository.workflow.SprintRepository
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
