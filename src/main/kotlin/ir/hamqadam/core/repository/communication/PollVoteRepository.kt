package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Poll
import ir.hamqadam.core.model.communication.PollVote
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollVoteRepository : JpaRepository<PollVote, UUID> {
    fun existsByIdAndUserId (pollId: UUID, userId: UUID): Boolean
}