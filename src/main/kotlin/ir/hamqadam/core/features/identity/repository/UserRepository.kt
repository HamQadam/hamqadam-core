package ir.hamqadam.core.features.identity.repository

import ir.hamqadam.core.features.identity.model.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface UserRepository : JpaRepository<User, UUID> {
    fun findByEmail(email: String): User?

    fun existsByEmail(email: String): Boolean

    fun findByTelegramId(chatId: String): Optional<User>

    fun existsByTelegramId(chatId: String): Boolean

    // New method: Find all users with a non-null telegramId
    fun findAllByTelegramIdIsNotNull(): List<User>
}
