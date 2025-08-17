package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Reaction
import ir.hamqadam.core.model.identity.User
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface ReactionRepository : JpaRepository<Reaction, UUID> {
    /**
     * Finds an existing reaction from a specific user on a specific entity.
     * Useful for updating a reaction (e.g., changing from LIKE to HEART) instead of creating a new one.
     */
    fun findByReacterAndParentEntityIdAndParentEntityType(
        reacter: User,
        parentEntityId: UUID,
        parentEntityType: String
    ): Optional<Reaction>
}