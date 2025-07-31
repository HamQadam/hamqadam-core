package ir.hamqadam.core.controller.dto.team

import ir.hamqadam.core.controller.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.identity.MemberStatus
import ir.hamqadam.core.model.shared.I18nString
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

// Request to create a new team
data class TeamCreationRequestDTO(
    @field:NotBlank @field:Size(min = 3, max = 50)
    val handle: String,

    @field:NotNull
    val name: I18nString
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