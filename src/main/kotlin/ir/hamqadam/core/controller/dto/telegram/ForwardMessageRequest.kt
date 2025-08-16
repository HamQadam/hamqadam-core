// src/main/kotlin/ir/hamqadam/core/controller/dto/telegram/ForwardMessageRequest.kt
package ir.hamqadam.core.controller.dto.telegram

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class ForwardMessageRequest(
    @field:NotBlank
    val fromChatId: String = "",
    @field:NotNull
    val messageId: Int = 0,
    @field:NotBlank
    val toChatId: String = ""
)