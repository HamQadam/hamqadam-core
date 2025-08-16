// src/main/kotlin/ir/hamqadam/core/service/NotificationService.kt
package ir.hamqadam.core.service

import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.RestTemplate
import org.springframework.web.client.postForEntity
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpEntity
import org.springframework.http.MediaType

@Service
class NotificationService(
    @Value("\${hamqadam.url.bot-api}") private val botApiUrl: String,
    @Value("\${hamqadam.bot.api-key}") private val internalApiKey: String
) {
    private val restTemplate = RestTemplate()

    fun sendMessage(chatId: String, text: String, replyToMessageId: Int?, parseMode: String?) {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)

        val body = mapOf(
            "chat_id" to chatId,
            "message" to text,
            "reply_to_message_id" to replyToMessageId,
            "parse_mode" to parseMode
        )

        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/send", entity)
    }

    fun forwardMessage(fromChatId: String, messageId: Int, toChatId: String) {
        val headers = HttpHeaders()
        headers.contentType = MediaType.APPLICATION_JSON
        headers.set("X-API-Key", internalApiKey)

        val body = mapOf(
            "from_chat_id" to fromChatId,
            "message_id" to messageId,
            "to_chat_id" to toChatId
        )

        val entity = HttpEntity(body, headers)
        restTemplate.postForEntity<String>("$botApiUrl/api/messages/forward", entity)
    }
}