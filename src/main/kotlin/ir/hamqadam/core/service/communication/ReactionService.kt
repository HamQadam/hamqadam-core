package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.content.ReactionRequest
import ir.hamqadam.core.model.communication.Reaction
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.ReactionRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class ReactionService(
    private val repository: ReactionRepository,
    private val validator: PolymorphicTargetValidator,
) : BaseService<Reaction, UUID>(repository, "Reaction") {
    /**
     * Adds a reaction to an entity. If the user has already reacted to the same entity,
     * it updates the reaction type.
     */
    fun addOrUpdateReaction(
        request: ReactionRequest,
        reacter: User,
    ): Reaction {
        validator.validate(request.parentEntityType, request.parentEntityId)

        val existingReaction =
            repository.findByReacterAndParentEntityIdAndParentEntityType(
                reacter,
                request.parentEntityId,
                request.parentEntityType.uppercase(),
            )

        val reaction =
            existingReaction.orElse(
                Reaction(
                    reacter = reacter,
                    parentEntityId = request.parentEntityId,
                    parentEntityType = request.parentEntityType.uppercase(),
                    reactionType = request.reactionType.uppercase(),
                ),
            )
        // Update type if it already exists
        reaction.reactionType = request.reactionType.uppercase()

        return repository.save(reaction)
    }
}
