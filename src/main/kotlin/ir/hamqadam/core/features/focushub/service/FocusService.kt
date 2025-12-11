package ir.hamqadam.core.features.focushub.service

import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.focushub.dto.NoteRequest
import ir.hamqadam.core.features.focushub.model.Note
import ir.hamqadam.core.features.focushub.repositories.NoteRepository
import jakarta.transaction.Transactional
import org.springframework.stereotype.Service

// --- Service ---
@Service
@Transactional
class FocusService(
    private val noteRepository: NoteRepository,
    private val userService: UserService
) {
    fun createNote(req: NoteRequest, username: String): Note {
        val user = userService.findByEmail(username)!!
        return noteRepository.save(
            Note(
                owner = user,
                title = req.title,
                content = req.content,
                color = req.color,
                cluster = req.cluster
            )
        )
    }

    fun getUserNotes(username: String): List<Note> {
        val user = userService.findByEmail(username)!!
        return noteRepository.findAllByOwnerIdOrderByOrderIndex(user.id)
    }

    // Add delete/update/reorder logic here
}