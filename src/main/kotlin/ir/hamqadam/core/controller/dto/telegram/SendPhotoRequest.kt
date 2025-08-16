// src/main/kotlin/ir/hamqadam/core/controller/dto/telegram/SendPhotoRequest.kt
package ir.hamqadam.core.controller.dto.telegram

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotNull

data class SendPhotoRequest(
    @field:NotBlank
    val chatId: String = "",
    @field:NotBlank
    val photoUrl: String = "",
    val caption: String? = null,
    val replyToMessageId: Int? = null
)