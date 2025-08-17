package ir.hamqadam.core.service.gamification

import ir.hamqadam.core.dto.gamification.KudosCreationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.gamification.Kudos
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.gamification.KudosRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.common.LocaleService
import ir.hamqadam.core.service.notification.NotificationManager
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class KudosService(
    private val kudosRepository: KudosRepository,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager,
    private val validator: PolymorphicTargetValidator,
    private val localeService: LocaleService
) : BaseService<Kudos, UUID>(kudosRepository, "Kudos") {

    /**
     * Allows a user to give kudos (a form of appreciation) to another user.
     *
     * @param request The DTO containing the details of the kudos.
     * @param giver The user who is giving the kudos.
     * @return The created Kudos entity.
     * @throws BadRequestException if a user tries to give kudos to themselves.
     * @throws ResourceNotFoundException if the receiver user does not exist.
     */
    fun giveKudos(request: KudosCreationRequest, giver: User): Kudos {
        if (giver.id == request.receiverId) {
            throw BadRequestException("kudos.give.self") // Cannot give kudos to yourself
        }

        val receiver = userRepository.findById(request.receiverId)
            .orElseThrow { ResourceNotFoundException("User", "id", request.receiverId) }

        // Optionally, validate the parent entity if it exists
        if (request.parentEntityId != null && request.parentEntityType != null) {
            validator.validate(request.parentEntityType, request.parentEntityId)
        }

        val kudos = Kudos(
            giver = giver,
            receiver = receiver,
            message = request.message,
            scopeId = request.parentEntityId,
            scopeType = null // This can be enhanced to map parentEntityType to AssignmentScope
        )

        val savedKudos = kudosRepository.save(kudos)

        // Notify the receiver
        val notificationMessage = localeService.getI18nMessage(
            "notification.kudos.received", // New key in properties file
            giver.fullName
        )
        notificationManager.notifyUser(receiver, notificationMessage, "/kudos/${savedKudos.id}")

        return savedKudos
    }
}