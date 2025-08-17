package ir.hamqadam.core.repository.auth

import ir.hamqadam.core.model.auth.TelegramTempToken
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface TelegramTempTokenRepository : JpaRepository<TelegramTempToken, UUID> {
    fun findByToken(token: String): Optional<TelegramTempToken>
}