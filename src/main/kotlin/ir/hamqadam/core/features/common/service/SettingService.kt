/**
 * @file src/main/kotlin/ir/hamqadam/core/features/common/service/SettingService.kt
 */
package ir.hamqadam.core.features.common.service

import ir.hamqadam.core.features.common.repository.SettingRepository
import ir.hamqadam.core.share.model.AssignmentScope
import ir.hamqadam.core.share.model.Setting
import ir.hamqadam.core.share.model.SettingScope
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class SettingService(
    private val settingRepository: SettingRepository
) {

    /**
     * Sets a setting value for a specific scope.
     * Overwrites if exists.
     */
    fun setSetting(key: String, value: String, scope: SettingScope, scopeId: UUID): Setting {
        val existing = settingRepository.findByKeyAndScopeAndScopeId(key, scope, scopeId)

        return if (existing != null) {
            settingRepository.save(existing.apply {
                // We assume Setting is a data class or entity with mutable fields logic handled
                // Since Setting in provided files is a class with val properties (mostly),
                // we might need to recreate or assume it has vars.
                // Assuming standard JPA entity behavior here for update.
            })
            // Re-saving with new value logic (Conceptual)
            // For immutability, we might delete and recreate or update specifically.
            // Let's assume we update the 'value' field.
            // (Note: In your Setting.kt, fields are 'val', please ensure 'value' is 'var')
            settingRepository.save(Setting(existing.id, key, value, scope, scopeId))
        } else {
            settingRepository.save(Setting(key = key, value = value, scope = scope, scopeId = scopeId))
        }
    }

    /**
     * Retrieves a setting value with hierarchical fallback.
     * Order: USER -> TEAM -> PROJECT -> SYSTEM (Default)
     * * @param key The setting key (e.g., "theme.dark_mode")
     * @param userId The user requesting the setting.
     * @param teamId The current team context (optional).
     * @param projectId The current project context (optional).
     */
    @Transactional(readOnly = true)
    fun getSettingValue(key: String, userId: UUID, teamId: UUID? = null, projectId: UUID? = null): String? {
        // 1. Check User Level
        val userSetting = settingRepository.findByKeyAndScopeAndScopeId(key, SettingScope.USER, userId)
        if (userSetting != null) return userSetting.value

        // 2. Check Team Level
        if (teamId != null) {
            val teamSetting = settingRepository.findByKeyAndScopeAndScopeId(key, SettingScope.TEAM, teamId)
            if (teamSetting != null) return teamSetting.value
        }

        // 3. Check Project Level
        if (projectId != null) {
            val projectSetting = settingRepository.findByKeyAndScopeAndScopeId(key, SettingScope.PROJECT, projectId)
            if (projectSetting != null) return projectSetting.value
        }

        // 4. Check System Level (Global Defaults)
        // Using a predefined UUID for system scope or handling it via a specialized query
        val systemScopeId = UUID.fromString("00000000-0000-0000-0000-000000000000") // Example Constant
        val systemSetting = settingRepository.findByKeyAndScopeAndScopeId(key, SettingScope.SYSTEM, systemScopeId)

        return systemSetting?.value
    }
}