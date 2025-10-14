package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.Poll
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollRepository : JpaRepository<Poll, UUID>