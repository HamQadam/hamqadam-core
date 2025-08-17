package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Poll
import ir.hamqadam.core.model.communication.PollOption
import ir.hamqadam.core.model.communication.PollVote
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollOptionRepository : JpaRepository<PollOption, UUID>