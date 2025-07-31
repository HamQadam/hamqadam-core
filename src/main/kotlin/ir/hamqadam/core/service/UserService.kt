package ir.hamqadam.core.service

import ir.hamqadam.core.model.identity.User
import org.springframework.stereotype.Repository
import java.util.Optional
import java.util.UUID

@Repository
interface UserService {
    fun registerNewUser(registrationRequest: ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest): User
    fun findByEmail(email: String): Optional<User>
    fun findById(id: UUID): Optional<User>
}