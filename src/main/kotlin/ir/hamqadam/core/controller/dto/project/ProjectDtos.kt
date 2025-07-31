// File: src/main/kotlin/ir/hamqadam/core/controller/dto/project/ProjectDtos.kt
package ir.hamqadam.core.controller.dto.project
import ir.hamqadam.core.controller.dto.common.UserSummaryDTO
import ir.hamqadam.core.model.shared.I18nString
import org.jetbrains.annotations.NotNull
import java.time.Instant
import java.util.*

data class ProjectCreationRequest(
    @field:NotNull val name: I18nString,
    @field:NotNull val description: I18nString
)

data class ProjectResponseDTO(
    val id: UUID,
    val name: I18nString,
    val descriptivePostId: UUID,
    val status: String,
    val creator: UserSummaryDTO, // Enriched creator info
    val createdAt: Instant,
    val updatedAt: Instant
)