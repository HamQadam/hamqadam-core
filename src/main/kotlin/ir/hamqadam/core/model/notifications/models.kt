package ir.hamqadam.core.model.notifications

// TODO(change this filename)
data class LoginNotificationRequest(
    val chatId: String,
    val accessToken: String,
)

data class SendMessageRequest(
    val chatId: String,
    val message: String,
    val replyToMessageId: Int? = null,
    val parseMode: String? = null,
)

data class ForwardMessageRequest(
    val fromChatId: String,
    val messageId: Int,
    val toChatId: String,
)
