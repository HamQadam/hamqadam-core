package ir.hamqadam.core.mapper

import ir.hamqadam.core.controller.dto.common.UserSummaryDTO
import ir.hamqadam.core.controller.dto.project.ProjectResponseDTO
import ir.hamqadam.core.controller.dto.team.TeamMemberDTO
import ir.hamqadam.core.controller.dto.team.TeamResponseDTO
import ir.hamqadam.core.controller.dto.user.UserResponseDTO
import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Project

// Using Kotlin Extension Functions for clean mapping
fun User.toSummaryDTO(): UserSummaryDTO {
    return UserSummaryDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        profilePictureUrl = this.profilePictureUrl
    )
}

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

// Mapper for Team entity to its Response DTO
// Note: This implementation assumes you will fetch user details for members separately
// to avoid N+1 query problems. For simplicity, it's not shown here.
fun Team.toResponseDTO(memberDetails: List<TeamMemberDTO>): TeamResponseDTO {
    return TeamResponseDTO(
        id = this.id,
        handle = this.handle,
        name = this.name,
        logoUrl = this.logoUrl,
        members = memberDetails, // Pass the enriched list of members
        createdAt = this.createdAt,
        updatedAt = this.updatedAt
    )
}

// Add this new mapper function
fun User.toResponseDTO(): UserResponseDTO {
    return UserResponseDTO(
        id = this.id.toString(),
        fullName = this.fullName,
        email = this.email,
        bio = this.bio,
        skills = this.skills,
        accountStatus = this.accountStatus,
        createdAt = this.createdAt
    )
}
