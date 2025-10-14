package ir.hamqadam.core.features.common.repository

import ir.hamqadam.core.features.notification.model.Notification
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * Repository for managing Notification entities.
 */
interface NotificationRepository : JpaRepository<Notification, UUID>