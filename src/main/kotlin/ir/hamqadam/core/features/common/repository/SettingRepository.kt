/**
 * @file src/main/kotlin/ir/hamqadam/core/features/common/repository/SettingRepository.kt
 */
package ir.hamqadam.core.features.common.repository

import ir.hamqadam.core.share.model.Setting
import ir.hamqadam.core.share.model.SettingScope
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SettingRepository : JpaRepository<Setting, UUID> {
    fun findByKeyAndScopeAndScopeId(key: String, scope: SettingScope, scopeId: UUID): Setting?
}