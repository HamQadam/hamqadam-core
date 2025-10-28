package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.Message
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface MessageRepository : JpaRepository<Message, UUID>