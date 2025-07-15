package ir.hamqadam.core.repository

import ir.hamqadam.core.model.Project
import ir.hamqadam.core.model.Project.ProjectStatus
import ir.hamqadam.core.model.Project.ProjectVisibility
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.*

@Repository
interface ProjectRepository : MongoRepository<Project?, String?> {
    /**
     * Finds a project by its unique handle.
     *
     * @param projectHandle The project handle to search for.
     * @return An Optional containing the project if found, or an empty Optional otherwise.
     */
    fun findByProjectHandle(projectHandle: String?): Optional<Project?>?

    /**
     * Checks if a project exists with the given project handle.
     *
     * @param projectHandle The project handle to check.
     * @return True if a project with this handle exists, false otherwise.
     */
    fun existsByProjectHandle(projectHandle: String?): Boolean

    /**
     * Finds projects by their status.
     *
     * @param status   The project status to filter by.
     * @param pageable Pagination information.
     * @return A page of projects with the specified status.
     */
    fun findByStatus(
        status: ProjectStatus?,
        pageable: Pageable?,
    ): Page<Project?>?

    /**
     * Finds projects by their visibility.
     *
     * @param visibility The project visibility to filter by.
     * @param pageable Pagination information.
     * @return A page of projects with the specified visibility.
     */
    fun findByVisibility(
        visibility: ProjectVisibility?,
        pageable: Pageable?,
    ): Page<Project?>?

    /**
     * Finds projects created by a specific user or team.
     * Searches within the embedded CreatorInfo object.
     *
     * @param creatorType The type of creator (USER or TEAM).
     * @param creatorId   The ID of the creator.
     * @param pageable    Pagination information.
     * @return A page of projects created by the specified creator.
     */
    fun findByCreatorInfo_CreatorTypeAndCreatorInfo_CreatorId(
        creatorType: Project.CreatorType?,
        creatorId: String?,
        pageable: Pageable?,
    ): Page<Project?>?

    /**
     * Finds projects where a specific team is a managing team.
     *
     * @param teamId   The ID of the managing team.
     * @param pageable Pagination information.
     * @return A page of projects managed by the specified team.
     */
    fun findByManagingTeamIdsContaining(
        teamId: String?,
        pageable: Pageable?,
    ): Page<Project?>?

    /**
     * Finds projects where a specific team is a contributing team.
     *
     * @param teamId   The ID of the contributing team.
     * @param pageable Pagination information.
     * @return A page of projects where the specified team is contributing.
     */
    fun findByContributingTeams_TeamId(
        teamId: String?,
        pageable: Pageable?,
    ): Page<Project?>?

    /**
     * Finds projects where a specific user is an individual contributor.
     * @param userId The ID of the individual contributor.
     * @param pageable Pagination information.
     * @return A page of projects where the user is an individual contributor.
     */
    fun findByIndividualContributors_UserId(
        userId: String?,
        pageable: Pageable?,
    ): Page<Project?>?
}
