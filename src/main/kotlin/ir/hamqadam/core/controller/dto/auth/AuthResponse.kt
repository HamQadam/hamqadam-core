package ir.hamqadam.core.controller.dto.auth

import ir.hamqadam.core.controller.dto.user.UserResponseDTO

data class AuthResponse(
    val accessToken: String,
    val user: UserResponseDTO, // **FIXED: Added user details**
    val tokenType: String = "Bearer"
)