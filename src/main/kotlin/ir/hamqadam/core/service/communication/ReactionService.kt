package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.content.ReactionRequest
import ir.hamqadam.core.model.communication.Reaction
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.ReactionRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ReactionService(
    private val repository: ReactionRepository,
    private val validator: PolymorphicTargetValidator
) : BaseService<Reaction, UUID>(repository, "Reaction") {

    fun addOrUpdateReaction(request: ReactionRequest, reacter: User): Reaction {
        validator.validate(request.parentEntityType, request.parentEntityId)

        val existingReaction = repository.findByReacterAndParentEntityIdAndParentEntityType(
            reacter, request.parentEntityId, request.parentEntityType.uppercase()
        )

        val reaction = existingReaction.orElse(
            Reaction(
                reacter = reacter,
                parentEntityId = request.parentEntityId,
                parentEntityType = request.parentEntityType.uppercase(),
                reactionType = request.reactionType
            )
        )
        reaction.reactionType = request.reactionType // Update type if it exists

        return repository.save(reaction)
    }
}