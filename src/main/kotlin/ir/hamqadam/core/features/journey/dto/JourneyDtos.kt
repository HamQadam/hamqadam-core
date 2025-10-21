package ir.hamqadam.core.features.journey.dto

import io.swagger.v3.oas.annotations.media.Schema
import ir.hamqadam.core.features.common.dto.UserSummaryDTO
import ir.hamqadam.core.features.journey.model.JourneyEntryPoint
import ir.hamqadam.core.features.journey.model.JourneyPath
import ir.hamqadam.core.features.journey.model.JourneyRole
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.UUID

// --- Request DTOs ---

@Schema(name = "JourneyCreationRequest", description = "Payload to create a new journey.")
data class JourneyCreationRequestDTO(
    @field:NotBlank
    @field:Size(min = 3, max = 60)
    @field:Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$", message = "Handle must be lowercase, alphanumeric, and contain dashes only.")
    @Schema(description = "Unique, URL-friendly handle.", example = "my-first-book")
    val handle: String,

    @field:NotBlank @field:Size(max = 100)
    @Schema(description = "Display name of the journey.", example = "My First Fantasy Novel")
    val name: String,

    @field:Size(max = 1024)
    @Schema(description = "A brief description of the journey's purpose.", required = false)
    val description: String?,

    @field:NotNull
    @Schema(description = "The primary path or theme of the journey.", example = "BOOK_WRITING")
    val path: JourneyPath,

    @field:NotNull
    @Schema(description = "The role of the creator in this journey.", example = "WRITER")
    val creatorRole: JourneyRole
)

@Schema(name = "JourneyUpdateRequest", description = "Payload to update a journey's details.")
data class JourneyUpdateRequestDTO(
    @field:NotBlank @field:Size(max = 100)
    @Schema(description = "New display name for the journey.")
    val name: String,

    @field:Size(max = 1024)
    @Schema(description = "Updated description.")
    val description: String?
)


// --- Response DTOs ---

@Schema(name = "JourneyMemberResponse", description = "Represents a member within a journey.")
data class JourneyMemberResponseDTO(
    val user: UserSummaryDTO,
    val role: JourneyRole?,
    val joinedAt: Instant
)

@Schema(name = "JourneyInviteResponse", description = "Details of a generated invitation.")
data class JourneyInviteResponseDTO(
    val inviteCode: String,
    val inviteLink: String, // A full, clickable link
    val expiresAt: Instant
)

@Schema(name = "JourneyResponse", description = "Detailed representation of a journey.")
data class JourneyResponseDTO(
    val id: UUID,
    val handle: String,
    val name: String,
    val description: String?,
    val path: JourneyPath,
    val members: List<JourneyMemberResponseDTO>,
    val createdAt: Instant
)


// DTO for anonymous user to reserve a journey
@Schema(name = "JourneyReservationRequest", description = "Payload to reserve a journey handle and details before signing up.")
data class JourneyReservationRequestDTO(
    @field:NotBlank @field:Size(min = 3, max = 60)
    @field:Pattern(regexp = "^[a-z0-9]+(?:-[a-z0-9]+)*$")
    val handle: String,

    @field:NotBlank @field:Size(max = 100)
    val name: String,
    @field:NotBlank @field:Size(max = 512)
    val intent: String,
    val description: String?,

    @field:NotNull
    val path: JourneyPath,

    @field:NotNull
    val creatorRole: JourneyRole
)

// DTO to give the reservation token back to the user
@Schema(name = "JourneyReservationResponse", description = "The reservation token needed to claim the journey upon sign-up.")
data class JourneyReservationResponseDTO(
    val reservationToken: String,
    val expiresAt: Instant
)

// New DTO for creating invites
@Schema(name = "JourneyInviteRequest", description = "Payload to create an invitation. Email is optional.")
data class JourneyInviteRequestDTO(
    @field:Email
    @Schema(description = "Email of the user to invite. If omitted, a general-use link is created.", required = false)
    val email: String?
)