package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Poll
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollRepository : JpaRepository<Poll, UUID>