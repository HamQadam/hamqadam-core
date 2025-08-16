// src/main/kotlin/ir/hamqadam/core/controller/dto/telegram/SendUserMessageRequest.kt
package ir.hamqadam.core.controller.dto.telegram

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class SendUserMessageRequest(
    @field:NotBlank
    val chatId: String = "",
    @field:NotBlank
    val messageText: String = "",
    val replyToMessageId: Int? = null,
    val parseMode: String? = null
)