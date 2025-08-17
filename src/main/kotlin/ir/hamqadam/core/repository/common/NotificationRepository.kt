package ir.hamqadam.core.repository.common

import ir.hamqadam.core.model.Notification
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * Repository for managing Notification entities.
 */
interface NotificationRepository : JpaRepository<Notification, UUID>