package ir.hamqadam.core.service.identity

import ir.hamqadam.core.dto.identity.UserProfileUpdateRequestDTO
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.identity.UserRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class IdentityService(
    private val userRepository: UserRepository,
) {
    @Transactional
    fun updateUserProfile(
        user: User,
        request: UserProfileUpdateRequestDTO,
    ): User {
        request.fullName?.let { user.fullName = it }
        request.bio?.let { user.bio = it }
        request.skills?.let { user.skills = it }
        request.profilePictureUrl?.let { user.profilePictureUrl = it }
        user.updatedAt = Instant.now()
        return userRepository.save(user)
    }
}
