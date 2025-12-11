/**
 * @file src/main/kotlin/ir/hamqadam/core/features/content/repository/ThemeRepository.kt
 */
package ir.hamqadam.core.features.content.repository

import ir.hamqadam.core.features.content.model.Theme
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ThemeRepository : JpaRepository<Theme, UUID> {
    fun findByTargetEntityIdAndTargetEntityType(targetEntityId: UUID, targetEntityType: String): Theme?
}