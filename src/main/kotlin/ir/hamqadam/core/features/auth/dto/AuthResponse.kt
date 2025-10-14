package ir.hamqadam.core.features.auth.dto

import ir.hamqadam.core.features.identity.dto.UserResponseDTO
import ir.hamqadam.core.features.rbac.dto.RoleResponseDTO

data class AuthResponse(
    val accessToken: String,
    val roles: List<RoleResponseDTO>,
    val user: UserResponseDTO, // **FIXED: Added user details**
    val tokenType: String = "Bearer"
)

data class TelegramLoginStartResponse(
    val loginUrl: String
)

data class TelegramRegisterStartResponse(
    val registerUrl: String
)