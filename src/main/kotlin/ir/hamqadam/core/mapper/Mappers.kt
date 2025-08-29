package ir.hamqadam.core.mapper

import ir.hamqadam.core.dto.common.UserSummaryDTO
import ir.hamqadam.core.dto.workflow.ProjectResponseDTO
import ir.hamqadam.core.dto.identity.TeamMemberDTO
import ir.hamqadam.core.dto.identity.TeamResponseDTO
import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Project

// User Mappers
fun User.toSummaryDTO(): UserSummaryDTO {
    return UserSummaryDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        profilePictureUrl = this.profilePictureUrl
    )
}

fun User.toResponseDTO(): UserResponseDTO {
    return UserResponseDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        email = this.email,
        bio = this.bio,
        skills = this.skills,
        accountStatus = this.accountStatus,
        profilePictureUrl = this.profilePictureUrl,
        createdAt = this.createdAt,
    )
}

// Project Mapper
fun Project.toResponseDTO(creatorSummary: UserSummaryDTO): ProjectResponseDTO {
    return ProjectResponseDTO(
        id = this.id,
        name = this.name,
        descriptivePostId = this.descriptivePost.id,
        status = this.status.name,
        creator = creatorSummary,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// Team Mapper
fun Team.toResponseDTO(memberDetails: List<TeamMemberDTO>): TeamResponseDTO {
    return TeamResponseDTO(
        id = this.id,
        handle = this.handle,
        name = this.name,
        logoUrl = this.logoUrl,
        members = memberDetails,
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}