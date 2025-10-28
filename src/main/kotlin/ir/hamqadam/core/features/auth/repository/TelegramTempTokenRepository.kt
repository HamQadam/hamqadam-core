package ir.hamqadam.core.features.auth.repository

import ir.hamqadam.core.features.auth.model.TelegramTempToken
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface TelegramTempTokenRepository : JpaRepository<TelegramTempToken, UUID> {
    fun findByToken(token: String): Optional<TelegramTempToken>
}