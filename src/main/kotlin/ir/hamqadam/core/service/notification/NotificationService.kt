package ir.hamqadam.core.service.notification

import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity

@Service
class NotificationService(
    @Value("\${hamqadam.url.bot-api}") private val botApiUrl: String,
    @Value("\${hamqadam.bot.api-key}") private val internalApiKey: String,
) {
    private val restTemplate = RestTemplate()

    /**
     * Sends a login notification to the Telegram bot for a specific user.
     * This is used to sync the web login state with the bot.
     *
     * @param telegramChatId The unique chat ID of the Telegram user.
     * @param accessToken The JWT token to be stored by the bot.
     */
    fun sendLoginNotificationToBot(
        telegramChatId: String,
        accessToken: String,
    ) {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)

        val body =
            mapOf(
                "chat_id" to telegramChatId,
                "access_token" to accessToken,
            )
        val entity = HttpEntity(body, headers)
        try {
            restTemplate.postForEntity<String>("$botApiUrl/api/notify/login", entity)
        } catch (e: Exception) {
            // Log the error but do not throw an exception to avoid breaking the main flow
            println("Failed to send login notification to bot for chat ID $telegramChatId: ${e.message}")
        }
    }

    fun sendMessage(
        chatId: String,
        text: String,
        replyToMessageId: Int?,
        parseMode: String?,
    ) {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)

        val body =
            mapOf(
                "chat_id" to chatId,
                "message" to text,
                "reply_to_message_id" to replyToMessageId,
                "parse_mode" to parseMode,
            )

        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/send", entity)
    }

    fun forwardMessage(
        fromChatId: String,
        messageId: Int,
        toChatId: String,
    ) {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)

        val body =
            mapOf(
                "from_chat_id" to fromChatId,
                "message_id" to messageId,
                "to_chat_id" to toChatId,
            )

        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/forward", entity)
    }

    /**
     * Helper function to create standard headers for API calls.
     */
    private fun createHeaders(): HttpHeaders {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)
        return headers
    }
}
