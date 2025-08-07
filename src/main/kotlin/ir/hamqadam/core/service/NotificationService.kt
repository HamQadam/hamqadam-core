package ir.hamqadam.core.service

import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.util.*

@Service
class NotificationService {
    private val logger = LoggerFactory.getLogger(javaClass)

    fun sendNotification(
        recipientId: UUID,
        messageKey: String,
        relatedEntityType: String,
        relatedEntityId: UUID,
        actorId: UUID,
    ) {
        // call a feign client to push server
        logger.info("NOTIFICATION for user $recipientId: '$messageKey' on $relatedEntityType($relatedEntityId) by user $actorId")
    }
}
