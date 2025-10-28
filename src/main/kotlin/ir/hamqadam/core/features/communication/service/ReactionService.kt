package ir.hamqadam.core.features.communication.service

import ir.hamqadam.core.features.communication.model.Reaction
import ir.hamqadam.core.features.communication.repository.ReactionRepository
import ir.hamqadam.core.features.content.dto.ReactionRequest
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.share.service.BaseService
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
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
