package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Message
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface MessageRepository : JpaRepository<Message, UUID>