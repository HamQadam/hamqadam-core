package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.Event
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.*

// --- Repo ---
@Repository
interface EventRepository : JpaRepository<Event, UUID> {
    // Find events in a specific time range for a user (simplified)
    fun findAllByCreatorId(creatorId: UUID): List<Event>
}