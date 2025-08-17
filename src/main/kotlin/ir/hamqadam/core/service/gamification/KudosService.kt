package ir.hamqadam.core.service.gamification

import ir.hamqadam.core.dto.gamification.KudosCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.gamification.Kudos
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.shared.I18nString
import ir.hamqadam.core.repository.gamification.KudosRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.notification.NotificationManager
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class KudosService(
    private val kudosRepository: KudosRepository,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager
) {
    fun giveKudos(request: KudosCreationRequest, giver: User): Kudos {
        val receiver = userRepository.findById(request.receiverId)
            .orElseThrow { ResourceNotFoundException("User", "id", request.receiverId) }

        val kudos = Kudos(
            giver = giver,
            receiver = receiver,
            message = request.message,
            scopeId = request.parentEntityId,
            scopeType = null // Logic to determine scope type can be added
        )

        val savedKudos = kudosRepository.save(kudos)

        // Notify the receiver
        val notificationMessage = I18nString(
            en = "${giver.fullName.en} gave you kudos!",
            fa = "${giver.fullName.fa} به شما قدردانی کرد!",
            ar = null
        )
        notificationManager.notifyUser(receiver, notificationMessage, "/kudos/${savedKudos.id}")

        return savedKudos
    }
}