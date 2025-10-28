package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.PollVote
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollVoteRepository : JpaRepository<PollVote, UUID> {
    fun existsByIdAndUserId (pollId: UUID, userId: UUID): Boolean
}