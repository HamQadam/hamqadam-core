package ir.hamqadam.core.features.notification.service

import ir.hamqadam.core.features.common.repository.NotificationRepository
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.notification.model.Notification
import ir.hamqadam.core.share.model.I18nString
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
class NotificationManager(
    private val notificationRepository: NotificationRepository,
    private val emailService: EmailService,
    private val notificationService: NotificationService, // The existing Telegram service
) {
    private val logger: Logger = LoggerFactory.getLogger(this::class.java)

    @Transactional
    fun notifyUser(
        recipient: User,
        message: I18nString,
        link: String?,
    ) {
        // 1. Save notification to database
        notificationRepository.save(
            Notification(
                recipient = recipient,
                message = message,
                linkToEntity = link,
                isRead = false,
            ),
        )
        logger.info("Saved notification for user ${recipient.id}.")

        // 2. Send real-time notifications (async in a real app)
        val notificationText = message.en ?: message.fa ?: "You have a new notification."

        // Send via Email
        recipient.email?.let {
            try {
                emailService.sendSimpleMessage(it, "New Notification from Hamqadam", notificationText)
                logger.info("Sent email notification to ${recipient.email}.")
            } catch (e: Exception) {
                logger.error("Failed to send email notification to ${recipient.email}", e)
            }
        }

        // Send via Telegram
        recipient.telegramId?.let {
            try {
                notificationService.sendMessage(it, notificationText, null, null)
                logger.info("Sent Telegram notification to chat ID ${recipient.telegramId}.")
            } catch (e: Exception) {
                logger.error("Failed to send Telegram notification to ${recipient.telegramId}", e)
            }
        }
    }
}
