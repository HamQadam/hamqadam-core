package ir.hamqadam.core.features.focushub.dto

import java.util.UUID

// --- DTOs ---
data class NoteRequest(
    val title: String,
    val content: String?,
    val color: String?,
    val cluster: String
)

data class NoteResponse(
    val id: UUID,
    val title: String,
    val content: String?,
    val color: String?,
    val cluster: String,
    val orderIndex: Int
)