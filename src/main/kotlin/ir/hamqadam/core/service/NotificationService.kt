package ir.hamqadam.core.service

import java.util.UUID

// ... Interface definition
interface NotificationService {
    fun sendNotification(recipientId: UUID, messageKey: String, relatedEntityType: String, relatedEntityId: UUID, actorId: UUID)
}
