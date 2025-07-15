package ir.hamqadam.core.repository

import ir.hamqadam.core.model.Notification
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface NotificationRepository : MongoRepository<Notification?, String?> {
    /**
     * Finds notifications for a specific recipient, ordered by creation date descending.
     * @param recipientUserId The ID of the recipient user.
     * @param pageable Pagination and sorting information.
     * @return A page of notifications.
     */
    fun findByRecipientUserIdOrderByCreatedAtDesc(
        recipientUserId: String?,
        pageable: Pageable?,
    ): Page<Notification?>?

    /**
     * Finds unread notifications for a specific recipient.
     * @param recipientUserId The ID of the recipient user.
     * @param pageable Pagination and sorting information.
     * @return A page of unread notifications.
     */
    fun findByRecipientUserIdAndReadFalseOrderByCreatedAtDesc(
        recipientUserId: String?,
        pageable: Pageable?,
    ): Page<Notification?>?

    /**
     * Counts unread notifications for a specific recipient.
     * @param recipientUserId The ID of the recipient user.
     * @return The count of unread notifications.
     */
    fun countByRecipientUserIdAndReadFalse(recipientUserId: String?): Long
}
