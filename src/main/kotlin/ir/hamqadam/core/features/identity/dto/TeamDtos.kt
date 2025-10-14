package ir.hamqadam.core.features.identity.dto

import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.identity.model.MemberStatus
import ir.hamqadam.core.share.model.I18nString
import jakarta.validation.Valid
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

// Request to create a new team
data class TeamCreationRequestDTO(
    @field:NotBlank(message = "{validation.team.handle.notBlank}")
    @field:Size(min = 3, max = 50, message = "{validation.team.handle.size}")
    val handle: String,

    @field:Valid
    @field:NotNull
    val name: I18nString
)

/**
 * [NEW] DTO for updating an existing team's information.
 * All fields are optional to allow partial updates.
 */
data class TeamUpdateRequestDTO(
    @field:Valid
    val name: I18nString?,

    val logoUrl: String?
)


// Request to invite a user to a team
data class TeamInviteRequestDTO(
    @field:NotNull
    val userIdToInvite: UUID,
    val roles: List<String> = listOf("MEMBER")
)


// A detailed DTO for a team member
data class TeamMemberDTO(
    val user: UserSummaryDTO,
    val roles: List<String>,
    val joinDate: Instant,
    val statusInTeam: MemberStatus
)

// The main response DTO for a team
data class TeamResponseDTO(
    val id: UUID,
    val handle: String,
    val name: I18nString,
    val logoUrl: String?,
    val members: List<TeamMemberDTO>, // Use the detailed member DTO
    val createdAt: Instant,
    val updatedAt: Instant
)