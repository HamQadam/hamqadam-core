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
import org.slf4j.LoggerFactory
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
    private val localeService: LocaleService,
) : BaseService<Kudos, UUID>(kudosRepository, "Kudos") {
    private val logger = LoggerFactory.getLogger(this::class.java)

    /**
     * Allows a user to give kudos (a form of appreciation) to another user.
     *
     * @param request The DTO containing the details of the kudos.
     * @param giver The user who is giving the kudos.
     * @return The created Kudos entity.
     * @throws BadRequestException if a user tries to give kudos to themselves.
     * @throws ResourceNotFoundException if the receiver user does not exist.
     */
    @Transactional
    fun giveKudos(
        request: KudosCreationRequest,
        giver: User,
    ): Kudos {
        if (giver.id == request.receiverId) {
            throw BadRequestException("kudos.give.self") // Cannot give kudos to yourself
        }

        val receiver =
            userRepository
                .findById(request.receiverId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.receiverId) }

        request.parentEntityId?.let { id ->
            request.parentEntityType?.let { type ->
                validator.validate(type, id)
            } ?: throw ResourceNotFoundException("Kudos", "id", request.receiverId)
        }

        return kudosRepository
            .save(
                Kudos(
                    giver = giver,
                    receiver = receiver,
                    message = request.message,
                    scopeId = request.parentEntityId,
                    scopeType = null, // This can be enhanced to map parentEntityType to AssignmentScope
                ),
            ).also {
                notificationManager.notifyUser(
                    receiver,
                    localeService.getI18nMessage(
                        "notification.kudos.received",
                        giver.fullName,
                    ),
                    "/kudos/${it.id}",
                )
                logger.info(
                    "Kudos '{}' given by '{}' to '{}' for scope '{}:{}'.",
                    it.id,
                    giver.email,
                    receiver.email,
                    it.scopeType,
                    it.scopeId,
                )
            }
    }
}
