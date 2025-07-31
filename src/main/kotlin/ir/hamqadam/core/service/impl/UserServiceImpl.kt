package ir.hamqadam.core.service.impl

import ir.hamqadam.core.controller.dto.auth.UserRegistrationRequest
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.rbac.RoleAssignment
import ir.hamqadam.core.repository.RoleAssignmentRepository
import ir.hamqadam.core.repository.RoleRepository
import ir.hamqadam.core.repository.UserRepository
import ir.hamqadam.core.service.UserService
import jakarta.validation.ValidationException
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*


@Service
@Transactional
class UserServiceImpl(
    private val userRepository: UserRepository,
    private val passwordEncoder: PasswordEncoder,
    private val roleAssignmentRepository: RoleAssignmentRepository,
    private val roleRepository: RoleRepository
) : UserService {

    // Add a logger companion object
    companion object {
        private val logger: Logger = LoggerFactory.getLogger(UserServiceImpl::class.java)
    }

    override fun registerNewUser(registrationRequest: UserRegistrationRequest): User {
        if (userRepository.existsByEmail(registrationRequest.email)) {
            // Use jakarta.validation.ValidationException instead of custom one if you prefer
            throw ValidationException("auth.email.inUse")
        }
        val newUser = User(
            email = registrationRequest.email,
            passwordHash = passwordEncoder.encode(registrationRequest.password),
            fullName = registrationRequest.fullName,
            telegramId = null, // Ensure all non-nullable fields are initialized
            bio = null,
            skills = null
        )
        val savedUser = userRepository.save(newUser)

        // Assign default "USER" role
        roleRepository.findByName("USER").ifPresent { userRole ->
            val assignment = RoleAssignment(
                user = savedUser,
                role = userRole,
                scope = ir.hamqadam.core.model.shared.AssignmentScope.SYSTEM, // Use the enum correctly
                scopeId = null // System-wide role
            )
            roleAssignmentRepository.save(assignment)
        }

        logger.info("Registered new user with email: ${savedUser.email} and assigned USER role.")
        return savedUser
    }

    @Transactional(readOnly = true)
    override fun findByEmail(email: String): Optional<User> = userRepository.findByEmail(email)

    @Transactional(readOnly = true)
    override fun findById(id: UUID): Optional<User> = userRepository.findById(id)
}