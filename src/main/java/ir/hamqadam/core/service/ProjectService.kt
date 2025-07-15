package ir.hamqadam.core.service

import ir.hamqadam.core.model.Project
import ir.hamqadam.core.model.Project.ProjectStatus
import ir.hamqadam.core.model.Project.ProjectVisibility
import ir.hamqadam.core.model.User
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.*

// Assuming needed for actingUser or contributor info
// Assuming needed for team info
interface ProjectService {
    /**
     * Creates a new project.
     * The descriptive post should be created separately and its ID provided.
     *
     * @param projectName         i18n map of the project name.
     * @param projectHandle       Unique handle for the project (optional).
     * @param descriptivePostId   ID of the descriptive post.
     * @param creatorInfo         Information about the creator (User or Team).
     * @param visibility          Visibility of the project.
     * @param initialStatus       Initial status of the project (from Project.ProjectStatus enum).
     * @param managingTeamIds     List of IDs of teams initially managing the project.
     * @param actingUser          The user performing the creation action.
     * @return The created Project object.
     * @throws ir.hamqadam.core.exception.ValidationException if data is invalid (e.g., handle exists).
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if creator entity or post not found.
     */
    fun createProject(
        projectName: MutableMap<String?, String?>?,
        projectHandle: String?,
        descriptivePostId: String?,
        creatorInfo: Project.CreatorInfo?,
        visibility: ProjectVisibility?,
        initialStatus: ProjectStatus?,
        managingTeamIds: MutableList<String?>?,
        actingUser: User?
    ): Project?

    /**
     * Finds a project by its ID.
     *
     * @param projectId The ID of the project.
     * @return An Optional containing the project if found.
     */
    fun findProjectById(projectId: String?): Optional<Project?>?

    /**
     * Finds a project by its unique handle.
     *
     * @param projectHandle The handle of the project.
     * @return An Optional containing the project if found.
     */
    fun findProjectByHandle(projectHandle: String?): Optional<Project?>?

    /**
     * Updates an existing project's information.
     *
     * @param projectId         The ID of the project to update.
     * @param updatedFields     A map or DTO containing fields to update (e.g., name, description, status, visibility).
     * For this example, specific fields are listed.
     * @param actingUserId      ID of the user performing the update (for permission checks).
     * @return The updated Project object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if project not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     */
    fun updateProjectInfo(
        projectId: String?,
        projectName: MutableMap<String?, String?>?,  // i18n
        visibility: ProjectVisibility?,
        projectGoals: MutableMap<String?, String?>?,  // i18n
        projectScope: MutableMap<String?, String?>?,  // i18n
        // ... other updatable general fields
        actingUserId: String?
    ): Project?

    /**
     * Changes the status of a project (Phase 1 fixed workflow).
     *
     * @param projectId    The ID of the project.
     * @param newStatus    The new status for the project.
     * @param actingUserId ID of the user performing the action.
     * @return The updated Project object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if project not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if actingUser lacks permission.
     * @throws ir.hamqadam.core.exception.ValidationException if status transition is invalid.
     */
    fun changeProjectStatus(projectId: String?, newStatus: ProjectStatus?, actingUserId: String?): Project?

    /**
     * Adds a team as a managing or contributing team to a project.
     *
     * @param projectId    The ID of the project.
     * @param teamId       The ID of the team to add.
     * @param isManaging   True if the team is a managing team, false if contributing.
     * @param roleInProject Optional role description for the team in the project.
     * @param actingUserId ID of the user performing the action.
     * @return The updated Project object.
     */
    fun addTeamToProject(
        projectId: String?,
        teamId: String?,
        isManaging: Boolean,
        roleInProject: String?,
        actingUserId: String?
    ): Project?

    /**
     * Removes a team from a project.
     *
     * @param projectId    The ID of the project.
     * @param teamId       The ID of the team to remove.
     * @param actingUserId ID of the user performing the action.
     * @return The updated Project object.
     */
    fun removeTeamFromProject(projectId: String?, teamId: String?, actingUserId: String?): Project?

    /**
     * Adds an individual contributor to a project.
     *
     * @param projectId                 The ID of the project.
     * @param contributorUserId         The ID of the user to add.
     * @param roleInProject             Role of the individual in the project.
     * @param contributionDescription   i18n map describing their contribution.
     * @param actingUserId              ID of the user performing the action.
     * @return The updated Project object.
     */
    fun addIndividualContributorToProject(
        projectId: String?,
        contributorUserId: String?,
        roleInProject: String?,
        contributionDescription: MutableMap<String?, String?>?,
        actingUserId: String?
    ): Project?

    /**
     * Removes an individual contributor from a project.
     *
     * @param projectId         The ID of the project.
     * @param contributorUserId The ID of the user to remove.
     * @param actingUserId      ID of the user performing the action.
     * @return The updated Project object.
     */
    fun removeIndividualContributorFromProject(
        projectId: String?,
        contributorUserId: String?,
        actingUserId: String?
    ): Project?

    /**
     * Finds projects managed by a specific team.
     *
     * @param teamId   The ID of the managing team.
     * @param pageable Pagination information.
     * @return A Page of Projects.
     */
    fun findProjectsByManagingTeam(teamId: String?, pageable: Pageable?): Page<Project?>?

    /**
     * Finds projects where a specific team is contributing.
     *
     * @param teamId   The ID of the contributing team.
     * @param pageable Pagination information.
     * @return A Page of Projects.
     */
    fun findProjectsByContributingTeam(teamId: String?, pageable: Pageable?): Page<Project?>?

    /**
     * Finds projects where a specific user is an individual contributor.
     * @param userId The ID of the user.
     * @param pageable Pagination information.
     * @return A Page of Projects.
     */
    fun findProjectsByIndividualContributor(userId: String?, pageable: Pageable?): Page<Project?>?

    /**
     * Finds projects created by a specific user or team.
     * @param creatorType The type of creator (USER or TEAM).
     * @param creatorId The ID of the creator.
     * @param pageable Pagination information.
     * @return A Page of Projects.
     */
    fun findProjectsByCreator(
        creatorType: Project.CreatorType?,
        creatorId: String?,
        pageable: Pageable?
    ): Page<Project?>?

    /**
     * Searches for public projects based on a query (e.g., name, description).
     * @param query The search query.
     * @param pageable Pagination information.
     * @return A Page of matching public Projects.
     */
    fun searchPublicProjects(
        query: String?,
        pageable: Pageable?
    ): Page<Project?>? // --- Simplified Task Management for Phase 1 (as discussed for API, services expose this) ---
    // In a more complex system, Task would be its own entity and service.
    /**
     * Creates a simple task description within a project (Phase 1).
     * This might append to a list of task descriptions in the Project model or link to a simple Post.
     * For this example, let's assume it adds a simple task object to a list in Project.
     *
     * @param projectId       The ID of the project.
     * @param taskTitle       i18n map for the task title.
     * @param taskDescription i18n map for the task description.
     * @param assigneeUserId  Optional ID of the user assigned to the task.
     * @param actingUserId    ID of the user creating the task.
     * @return The updated Project object with the new task info.
     */
    // Project createTaskInProject(String projectId,
    //                             Map<String, String> taskTitle,
    //                             Map<String, String> taskDescription,
    //                             String assigneeUserId,
    //                             String actingUserId);
    /**
     * Updates the status of a simple task within a project (Phase 1).
     *
     * @param projectId    The ID of the project.
     * @param taskId       The identifier for the task within the project.
     * @param newStatus    The new status for the task.
     * @param actingUserId ID of the user updating the task.
     * @return The updated Project object.
     */
    // Project updateTaskStatusInProject(String projectId, String taskId, String newStatus, String actingUserId);
}