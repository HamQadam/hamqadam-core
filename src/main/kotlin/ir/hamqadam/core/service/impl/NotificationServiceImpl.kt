package ir.hamqadam.core.service.impl
import ir.hamqadam.core.service.NotificationService
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class NotificationServiceImpl : NotificationService {
    private val logger = LoggerFactory.getLogger(javaClass)

    override fun sendNotification(recipientId: UUID, messageKey: String, relatedEntityType: String, relatedEntityId: UUID, actorId: UUID) {
        // In a real app, this would save a Notification entity to the DB
        // and potentially push it via WebSockets or send an email.
        logger.info("NOTIFICATION for user $recipientId: '$messageKey' on $relatedEntityType($relatedEntityId) by user $actorId")
    }
}
