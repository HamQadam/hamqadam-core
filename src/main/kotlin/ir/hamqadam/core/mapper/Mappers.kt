package ir.hamqadam.core.mapper

import ir.hamqadam.core.features.infrastructure.dto.DomainResponseDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraResponseDTO
import ir.hamqadam.core.features.infrastructure.dto.RepositoryResponseDTO
import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.identity.dto.TeamMemberDTO
import ir.hamqadam.core.features.identity.dto.TeamResponseDTO
import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.identity.model.Team
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.infrastructure.model.Domain
import ir.hamqadam.core.features.infrastructure.model.GitRepository
import ir.hamqadam.core.features.infrastructure.model.Infrastructure
import ir.hamqadam.core.features.journey.dto.JourneyMemberResponseDTO
import ir.hamqadam.core.features.journey.dto.JourneyResponseDTO
import ir.hamqadam.core.features.journey.model.Journey
import ir.hamqadam.core.features.journey.model.JourneyPresence
import ir.hamqadam.core.features.workflow.dto.ProjectResponseDTO
import ir.hamqadam.core.features.workflow.dto.ProjectSummaryDTO
import ir.hamqadam.core.features.workflow.dto.TaskResponseDTO
import ir.hamqadam.core.features.workflow.model.Project
import ir.hamqadam.core.features.workflow.model.Task

// --- User Mappers ---
fun User.toSummaryDTO(): UserSummaryDTO =
    UserSummaryDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        profilePictureUrl = this.profilePictureUrl,
    )

fun User.toResponseDTO(): UserResponseDTO =
    UserResponseDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        email = this.email,
        bio = this.bio,
        skills = this.skills,
        accountStatus = this.accountStatus,
        profilePictureUrl = this.profilePictureUrl,
        createdAt = this.createdAt,
    )

// --- Project Mapper (UPDATED) ---
fun Project.toResponseDTO(creatorSummary: UserSummaryDTO): ProjectResponseDTO =
    ProjectResponseDTO(
        id = this.id,
        name = this.name,
        descriptivePostId = this.descriptivePost.id,
        status = this.status.name,
        // [NEW Mappings]
        colorCode = this.colorCode,
        logoUrl = this.logoUrl,
        deadline = this.deadline,

        creator = creatorSummary,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
    )

// --- Team Mapper ---
fun Team.toResponseDTO(memberDetails: List<TeamMemberDTO>): TeamResponseDTO =
    TeamResponseDTO(
        id = this.id,
        handle = this.handle,
        name = this.name,
        logoUrl = this.logoUrl,
        members = memberDetails,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
    )

// --- Infrastructure Mapper ---
fun Infrastructure.toResponseDTO(): InfraResponseDTO =
    InfraResponseDTO(
        id = this.id,
        handle = this.handle,
        name = this.name,
        status = this.status,
        ownerId = this.owner.id,
        domains = this.domains.map { it.toResponseDTO() }.toList(),
        repositories = this.repositories.map { it.toResponseDTO() }.toList(),
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
    )

fun Domain.toResponseDTO(): DomainResponseDTO =
    DomainResponseDTO(
        id = this.id,
        domainName = this.domainName,
        isPrimary = this.isPrimary,
    )

fun GitRepository.toResponseDTO(): RepositoryResponseDTO =
    RepositoryResponseDTO(
        id = this.id,
        url = this.url,
        type = this.type,
        branch = this.branch,
    )

// --- Journey Mapper ---
fun Journey.toResponseDTO(): JourneyResponseDTO =
    JourneyResponseDTO(
        id = this.id,
        handle = this.handle,
        name = this.name,
        description = this.description,
        path = this.path,
        members = this.members.map { it.toResponseDTO() }.sortedBy { it.joinedAt },
        createdAt = this.createdAt,
    )

fun JourneyPresence.toResponseDTO(): JourneyMemberResponseDTO =
    JourneyMemberResponseDTO(
        user = this.user.toSummaryDTO(),
        role = this.role,
        joinedAt = this.joinedAt,
    )

// [NEW] این تابع جدید را به انتهای فایل اضافه کنید
fun Task.toDto(): TaskResponseDTO {
    return TaskResponseDTO(
        id = this.id,
        title = this.title,
        description = this.description,
        status = this.status,
        priority = this.priority,
        project = ProjectSummaryDTO(this.project.id, this.project.name),
        assignee = this.assignee?.toSummaryDTO(), // فرض بر این است که toSummaryDTO برای User دارید
        tags = this.tags,
        estimatedMinutes = this.estimatedMinutes,
        loggedMinutes = this.loggedMinutes,
        dueDate = this.dueDate,
        isFocusForToday = this.isFocusForToday,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// You'll need a User -> UserSummaryDTO mapper like this
// fun User.toSummaryDTO(): UserSummaryDTO = UserSummaryDTO(...)
