package ir.hamqadam.core.repository.identity

import ir.hamqadam.core.model.identity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface UserRepository : JpaRepository<User, UUID> {
    fun findByEmail(email: String): User?

    fun existsByEmail(email: String): Boolean

    fun findByTelegramId(chatId: String): Optional<User>

    fun existsByTelegramId(chatId: String): Boolean

    // New method: Find all users with a non-null telegramId
    fun findAllByTelegramIdIsNotNull(): List<User>
}