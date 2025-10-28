package ir.hamqadam.core.features.infrastructure.dto

import ir.hamqadam.core.features.infrastructure.model.InfrastructureStatus
import ir.hamqadam.core.features.infrastructure.model.RepositoryType
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Pattern
import jakarta.validation.constraints.Size
import java.time.Instant
import java.util.*

// --- Request DTOs ---

data class InfraCreationRequestDTO(
    @field:NotBlank(message = "{validation.infra.handle.notBlank}")
    @field:Size(min = 3, max = 50, message = "{validation.infra.handle.size}")
    @field:Pattern(regexp = "^[a-z0-9-]+$", message = "{validation.infra.handle.pattern}")
    val handle: String,
    @field:NotBlank(message = "{validation.infra.name.notBlank}")
    @field:Size(max = 100)
    val name: String,
    val journeyId: UUID? = null,
)

data class InfraUpdateRequestDTO(
    @field:NotBlank(message = "{validation.infra.name.notBlank}")
    @field:Size(max = 100)
    val name: String,
)

data class DomainRequestDTO(
    @field:NotBlank
    @field:Pattern(
        regexp = "^((?!-)[A-Za-z0-9-]{1,63}(?<!-)\\.)+[A-Za-z]{2,6}$",
        message = "{validation.domain.pattern}",
    )
    val domainName: String,
    val isPrimary: Boolean = false,
)

data class RepositoryRequestDTO(
    @field:NotBlank
    val url: String, // Add URL validation if needed
    val type: RepositoryType = RepositoryType.GIT,
    @field:NotBlank
    val branch: String = "main",
)

// --- Response DTOs ---

data class DomainResponseDTO(
    val id: UUID,
    val domainName: String,
    val isPrimary: Boolean,
)

data class RepositoryResponseDTO(
    val id: UUID,
    val url: String,
    val type: RepositoryType,
    val branch: String,
)

data class InfraResponseDTO(
    val id: UUID,
    val handle: String,
    val name: String,
    val status: InfrastructureStatus,
    val ownerId: UUID,
    val domains: List<DomainResponseDTO>,
    val repositories: List<RepositoryResponseDTO>,
    val createdAt: Instant,
    val updatedAt: Instant,
)

data class InfraLifecycleResponseDTO(
    val infraId: UUID,
    val status: InfrastructureStatus,
    val message: String,
)

data class InfraLogResponseDTO(
    val infraId: UUID,
    val logs: String, // In a real scenario, this could be a stream or a more complex object
)
