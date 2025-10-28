package ir.hamqadam.core.features.notification.dto

// TODO(change this filename)
data class LoginNotificationRequest(
    val chat_id: String,
    val access_token: String,
)

data class SendMessageRequest(
    val chat_id: String,
    val message: String,
    val reply_to_messageId: Int? = null,
    val parse_mode: String? = null,
)

data class ForwardMessageRequest(
    val from_chat_id: String,
    val message_id: Int,
    val to_chat_id: String,
)
