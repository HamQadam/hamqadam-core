package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.PollOption
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PollOptionRepository : JpaRepository<PollOption, UUID>