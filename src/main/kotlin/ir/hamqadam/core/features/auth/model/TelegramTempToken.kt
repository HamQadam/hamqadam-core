package ir.hamqadam.core.features.auth.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import java.time.LocalDateTime
import java.util.UUID

@Entity
data class TelegramTempToken(
    @Id
    val id: UUID = UUID.randomUUID(),
    val chatId: String,
    val token: String,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val expiresAt: LocalDateTime = LocalDateTime.now().plusMinutes(5) // Token expires in 5 minutes
)