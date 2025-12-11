package ir.hamqadam.core.features.focushub.repositories

import ir.hamqadam.core.features.focushub.model.Note
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

// --- Repository ---
@Repository
interface NoteRepository : JpaRepository<Note, UUID> {
    fun findAllByOwnerIdOrderByOrderIndex(ownerId: UUID): List<Note>
}