package ir.hamqadam.core.dto.auth

import ir.hamqadam.core.dto.identity.UserResponseDTO
import ir.hamqadam.core.dto.rbac.RoleResponseDTO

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