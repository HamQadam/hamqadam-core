package ir.hamqadam.core.features.notification.service

import ir.hamqadam.core.features.notification.dto.ForwardMessageRequest
import ir.hamqadam.core.features.notification.dto.LoginNotificationRequest
import ir.hamqadam.core.features.notification.dto.SendMessageRequest
import org.springframework.cloud.openfeign.FeignClient
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestHeader

@FeignClient(name = "telegramBotApi", url = "\${hamqadam.url.bot-api}")
interface TelegramBotClient {
    @PostMapping("/api/notify/login", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun sendLoginNotification(
        @RequestBody request: LoginNotificationRequest,
        @RequestHeader("X-API-Key") apiKey: String,
    ): String

    @PostMapping("/api/messages/send", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun sendMessage(
        @RequestBody request: SendMessageRequest,
        @RequestHeader("X-API-Key") apiKey: String,
    ): String

    @PostMapping("/api/messages/forward", consumes = [MediaType.APPLICATION_JSON_VALUE])
    fun forwardMessage(
        @RequestBody request: ForwardMessageRequest,
        @RequestHeader("X-API-Key") apiKey: String,
    ): String
}
