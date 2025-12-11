/**
 * @file src/main/kotlin/ir/hamqadam/core/features/content/service/ThemeService.kt
 */
package ir.hamqadam.core.features.content.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.content.model.Theme
import ir.hamqadam.core.features.content.repository.ThemeRepository
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ThemeService(
    private val themeRepository: ThemeRepository,
    private val validator: PolymorphicTargetValidator
) {

    fun createOrUpdateTheme(name: String, cssRules: String, targetEntityId: UUID, targetEntityType: String): Theme {
        validator.validate(targetEntityType, targetEntityId)

        val existingTheme = themeRepository.findByTargetEntityIdAndTargetEntityType(targetEntityId, targetEntityType.uppercase())

        return if (existingTheme != null) {
            existingTheme.name = name
            existingTheme.cssRules = cssRules
            existingTheme.updatedAt = java.time.Instant.now()
            themeRepository.save(existingTheme)
        } else {
            themeRepository.save(
                Theme(
                    name = name,
                    cssRules = cssRules,
                    targetEntityId = targetEntityId,
                    targetEntityType = targetEntityType.uppercase()
                )
            )
        }
    }

    @Transactional(readOnly = true)
    fun getTheme(targetEntityId: UUID, targetEntityType: String): Theme {
        return themeRepository.findByTargetEntityIdAndTargetEntityType(targetEntityId, targetEntityType.uppercase())
            ?: throw ResourceNotFoundException("Theme", "targetId", targetEntityId)
    }
}