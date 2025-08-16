// src/main/kotlin/ir/hamqadam/core/controller/dto/telegram/SendVideoRequest.kt
package ir.hamqadam.core.controller.dto.telegram

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class SendVideoRequest(
    @field:NotBlank
    val chatId: String = "",
    @field:NotBlank
    val videoUrl: String = "",
    val caption: String? = null,
    val replyToMessageId: Int? = null
)