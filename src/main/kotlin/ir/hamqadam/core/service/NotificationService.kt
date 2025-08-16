// src/main/kotlin/ir/hamqadam/core/service/NotificationService.kt
package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.telegram.ForwardMessageRequest
import ir.hamqadam.core.controller.dto.telegram.SendPhotoRequest
import ir.hamqadam.core.controller.dto.telegram.SendUserMessageRequest
import ir.hamqadam.core.controller.dto.telegram.SendVideoRequest
import org.springframework.beans.factory.annotation.Value
import org.springframework.http.HttpEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity

/**
 * Service to send notifications and messages to the Telegram bot backend.
 * This service acts as a secure intermediary between the Core API and the bot.
 */
@Service
class NotificationService(
    @Value("\${hamqadam.url.bot-api}") private val botApiUrl: String,
    @Value("\${hamqadam.bot.api-key}") private val internalApiKey: String
) {
    private val restTemplate = RestTemplate()

    /**
     * Sends a login notification to the Telegram bot for a specific user.
     * This is used to sync the web login state with the bot.
     *
     * @param telegramChatId The unique chat ID of the Telegram user.
     */
    fun sendLoginNotificationToBot(telegramChatId: String) {
        val headers = createHeaders()
        val body = mapOf("chat_id" to telegramChatId)
        val entity = HttpEntity(body, headers)
        try {
            restTemplate.postForEntity<String>("$botApiUrl/api/messages/login-notification", entity)
        } catch (e: Exception) {
            // Log the error but do not throw an exception to avoid breaking the main flow
            println("Failed to send login notification to bot for chat ID $telegramChatId: ${e.message}")
        }
    }

    /**
     * Sends a text message to a specified Telegram chat.
     *
     * @param request The DTO containing chat details and message content.
     */
    fun sendMessage(request: SendUserMessageRequest) {
        val headers = createHeaders()
        val body = mapOf(
            "chat_id" to request.chatId,
            "message" to request.messageText,
            "reply_to_message_id" to request.replyToMessageId,
            "parse_mode" to request.parseMode
        )
        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/send", entity)
    }

    /**
     * Sends a photo to a specified Telegram chat.
     *
     * @param request The DTO containing chat details, photo URL, and optional caption.
     */
    fun sendPhoto(request: SendPhotoRequest) {
        val headers = createHeaders()
        val body = mapOf(
            "chat_id" to request.chatId,
            "photo_url" to request.photoUrl,
            "caption" to request.caption,
            "reply_to_message_id" to request.replyToMessageId
        )
        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/send_photo", entity)
    }

    /**
     * Sends a video to a specified Telegram chat.
     *
     * @param request The DTO containing chat details, video URL, and optional caption.
     */
    fun sendVideo(request: SendVideoRequest) {
        val headers = createHeaders()
        val body = mapOf(
            "chat_id" to request.chatId,
            "video_url" to request.videoUrl,
            "caption" to request.caption,
            "reply_to_message_id" to request.replyToMessageId
        )
        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/send_video", entity)
    }

    /**
     * Forwards a message from one Telegram chat to another.
     *
     * @param request The DTO containing source and destination chat IDs and the message ID.
     */
    fun forwardMessage(request: ForwardMessageRequest) {
        val headers = createHeaders()
        val body = mapOf(
            "from_chat_id" to request.fromChatId,
            "message_id" to request.messageId,
            "to_chat_id" to request.toChatId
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