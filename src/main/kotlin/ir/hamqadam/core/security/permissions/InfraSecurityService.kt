package ir.hamqadam.core.security.permissions

import ir.hamqadam.core.features.infrastructure.repository.InfrastructureRepository
import org.springframework.stereotype.Service
import java.util.UUID

/**
 * This service provides custom security checks for infrastructure-related operations.
 * It is used in @PreAuthorize annotations to perform method-level security.
 * The bean name, by default, will be 'infraSecurityService' (the class name with a lowercase first letter),
 * which is exactly what our @PreAuthorize annotation is looking for.
 */
@Service("infraSecurityService") // Using @Service makes this class a discoverable Spring bean.
class InfraSecurityService(
    private val infraRepository: InfrastructureRepository
) {

    /**
     * Checks if the user identified by 'username' is the owner of the infrastructure
     * identified by 'infraId'.
     *
     * @param infraId The UUID of the infrastructure to check.
     * @param username The username (typically the email from the Principal) of the user making the request.
     * @return true if the user is the owner, false otherwise.
     */
    fun isOwner(infraId: UUID, username: String?): Boolean {
        // A null username cannot be an owner.
        if (username == null) {
            return false
        }

        // Find the infrastructure by its ID.
        val infraOptional = infraRepository.findById(infraId)

        // If the infrastructure doesn't exist, access should be denied.
        if (infraOptional.isEmpty) {
            return false
        }

        // Compare the infrastructure's owner's email with the provided username.
        val infra = infraOptional.get()
        return infra.owner.email == username
    }
}