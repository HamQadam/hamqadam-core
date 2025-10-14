package ir.hamqadam.core.features.notification.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.features.notification.dto.ForwardMessageRequest
import ir.hamqadam.core.features.notification.dto.LoginNotificationRequest
import ir.hamqadam.core.features.notification.dto.SendMessageRequest
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException

@Service
class NotificationService(
    @Value("\${hamqadam.bot.api-key}")
    private val internalApiKey: String,
    private val telegramBotClient: TelegramBotClient,
) {
    private val logger = LoggerFactory.getLogger(this::class.java)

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
        try {
            telegramBotClient.sendLoginNotification(
                LoginNotificationRequest(telegramChatId, accessToken),
                internalApiKey,
            )
            logger.info("Login notification sent to bot for chat ID '$telegramChatId}'.")
        } catch (e: HttpClientErrorException) {
            logger.error("Failed to send login notification to bot for chat ID '$telegramChatId': ${e.message}")
        }
    }

    /**
     * Sends a message to a Telegram chat.
     *
     * @param chatId The unique chat ID of the Telegram user or group.
     * @param text The message text to send.
     * @param replyToMessageId The ID of the message to reply to (optional).
     * @param parseMode The parse mode for the message (e.g., "HTML", optional).
     */
    fun sendMessage(
        chatId: String,
        text: String,
        replyToMessageId: Int?,
        parseMode: String?,
    ) {
        try {
            telegramBotClient.sendMessage(
                SendMessageRequest(chatId, text, replyToMessageId, parseMode),
                internalApiKey,
            )
            logger.info("Message sent to chat ID '$chatId'.")
        } catch (e: HttpClientErrorException) {
            logger.error("Failed to send message to chat ID '$chatId': ${e.message}")
            throw BadRequestException("notification.sendMessage.failed")
        }
    }

    /**
     * Forwards a message from one Telegram chat to another.
     *
     * @param fromChatId The chat ID of the source chat.
     * @param messageId The ID of the message to forward.
     * @param toChatId The chat ID of the destination chat.
     */
    fun forwardMessage(
        fromChatId: String,
        messageId: Int,
        toChatId: String,
    ) {
        try {
            telegramBotClient.forwardMessage(
                ForwardMessageRequest(fromChatId, messageId, toChatId),
                internalApiKey,
            )
            logger.info("Message '$messageId' forwarded from chat '$fromChatId' to '$toChatId'.")
        } catch (e: HttpClientErrorException) {
            logger.error("Failed to forward message '$messageId' from '$fromChatId' to '$toChatId': ${e.message}")
            throw BadRequestException("notification.forwardMessage.failed")
        }
    }
}
