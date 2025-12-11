package ir.hamqadam.core.features.content.service

import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import java.util.regex.Pattern

@Service
class MentionService(
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService
) {

    // Regex to find @username (assuming email prefix or a specific username field)
    // For simplicity, let's assume we match @email_prefix or distinct username if added.
    private val mentionPattern = Pattern.compile("@([a-zA-Z0-9_.-]+)")

    /**
     * Parses content, extracts mentions, and notifies users asynchronously.
     * @param content The text content (HTML or Markdown).
     * @param sourceEntityId ID of the entity where mention happened (e.g., Comment ID).
     * @param sourceEntityType Type of entity (e.g., "COMMENT", "POST").
     * @param actorName Name of the person who mentioned.
     */
    @Async
    fun processMentions(content: String, sourceEntityId: String, sourceEntityType: String, actorName: String) {
        val matcher = mentionPattern.matcher(content)
        val mentionedUsernames = mutableSetOf<String>()

        while (matcher.find()) {
            mentionedUsernames.add(matcher.group(1))
        }

        if (mentionedUsernames.isEmpty()) return

        // In a real app, optimize with findAllByUsernameIn(List)
        mentionedUsernames.forEach { username ->
            // Try to find user by email or handle. Assuming 'username' maps to email prefix for now
            // or specific username field if added to User model.
            // Here assuming a simple lookup strategy:
            val user = userRepository.findAll().firstOrNull {
                it.email?.substringBefore("@") == username || it.telegramId == username
            }

            user?.let {
                val message = localeService.getI18nMessage(
                    "notification.mention",
                    actorName,
                    sourceEntityType
                )
                notificationManager.notifyUser(
                    it,
                    message,
                    "/$sourceEntityType/$sourceEntityId".lowercase()
                )
            }
        }
    }
}