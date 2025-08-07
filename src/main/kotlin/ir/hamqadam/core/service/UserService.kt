package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.model.shared.AssignmentScope
import ir.hamqadam.core.repository.RoleAssignmentRepository
import ir.hamqadam.core.repository.RoleRepository
import ir.hamqadam.core.repository.UserRepository
import jakarta.validation.ValidationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*
import kotlin.jvm.optionals.getOrNull

@Service
@Transactional
class UserService(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val roleAssignmentRepository: RoleAssignmentRepository,
    private val roleRepository: RoleRepository,
) {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    fun registerNewUser(registrationRequest: UserRegistrationRequest): User {
        if (userRepository.existsByEmail(registrationRequest.email)) {
            throw ValidationException("auth.email.inUse")
        }

        val savedUser =
            userRepository.save(
                User(
                    email = registrationRequest.email,
                    passwordHash = passwordEncoder.encode(registrationRequest.password),
                    fullName = registrationRequest.fullName,
                    telegramId = null,
                    bio = null,
                    skills = null,
                ),
            )

        // Assign default "USER" role
        roleRepository.findByName("USER").ifPresent { userRole ->
            val assignment =
                RoleAssignment(
                    user = savedUser,
                    role = userRole,
                    scope = AssignmentScope.SYSTEM, // Use the enum correctly
                    scopeId = null, // System-wide role
                )
            roleAssignmentRepository.save(assignment)
        }

        logger.info("Registered new user with email: ${savedUser.email} and assigned USER role.")
        return savedUser
    }

    @Transactional(readOnly = true)
    fun findByEmail(email: String): User? = userRepository.findByEmail(email)

    //    why is this uuid?
    @Transactional(readOnly = true)
    fun findById(id: UUID): User? = userRepository.findById(id).getOrNull()
}
