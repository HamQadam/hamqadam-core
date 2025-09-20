package ir.hamqadam.core.mapper

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.dto.identity.TeamMemberDTO
import ir.hamqadam.core.dto.identity.TeamResponseDTO
import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.dto.infra.DomainResponseDTO
import ir.hamqadam.core.dto.infra.InfraResponseDTO
import ir.hamqadam.core.dto.infra.RepositoryResponseDTO
import ir.hamqadam.core.dto.journey.JourneyMemberResponseDTO
import ir.hamqadam.core.dto.journey.JourneyResponseDTO
import ir.hamqadam.core.dto.workflow.ProjectResponseDTO
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.infrastructure.Domain
import ir.hamqadam.core.model.infrastructure.GitRepository
import ir.hamqadam.core.model.infrastructure.Infrastructure
import ir.hamqadam.core.model.journey.Journey
import ir.hamqadam.core.model.journey.JourneyMember
import ir.hamqadam.core.model.workflow.Project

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

// Project Mapper
fun Project.toResponseDTO(creatorSummary: UserSummaryDTO): ProjectResponseDTO =
    ProjectResponseDTO(
        id = this.id,
        name = this.name,
        descriptivePostId = this.descriptivePost.id,
        status = this.status.name,
        creator = creatorSummary,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt,
    )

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

fun JourneyMember.toResponseDTO(): JourneyMemberResponseDTO =
    JourneyMemberResponseDTO(
        user = this.user.toSummaryDTO(), // Assumes a User -> UserSummaryDTO mapper exists
        role = this.role,
        joinedAt = this.joinedAt,
    )

// You'll need a User -> UserSummaryDTO mapper like this
// fun User.toSummaryDTO(): UserSummaryDTO = UserSummaryDTO(...)
