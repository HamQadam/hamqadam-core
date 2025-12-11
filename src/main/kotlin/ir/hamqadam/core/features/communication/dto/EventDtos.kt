package ir.hamqadam.core.features.communication.dto

import java.time.Instant
import java.util.UUID

// --- DTOs ---
data class EventRequest(
    val title: String,
    val description: String?,
    val startTime: Instant,
    val endTime: Instant,
    val location: String?
)

data class EventResponse(
    val id: UUID,
    val title: String,
    val description: String?,
    val startTime: Instant,
    val endTime: Instant,
    val location: String?
)