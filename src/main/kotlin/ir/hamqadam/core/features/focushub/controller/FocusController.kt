package ir.hamqadam.core.features.focushub.controller

import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.focushub.dto.NoteRequest
import ir.hamqadam.core.features.focushub.dto.NoteResponse
import ir.hamqadam.core.features.focushub.service.FocusService
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// --- Controller ---
@RestController
@RequestMapping("/api/v1/focus/notes")
@PreAuthorize("isAuthenticated()")
class FocusController(private val service: FocusService) {

    @GetMapping
    fun getMyNotes(@AuthenticationPrincipal user: UserDetails): ApiResponse<List<NoteResponse>> {
        val notes = service.getUserNotes(user.username).map {
            NoteResponse(it.id, it.title, it.content, it.color, it.cluster, it.orderIndex)
        }
        return ApiResponse.success(notes)
    }

    @PostMapping
    fun createNote(@RequestBody req: NoteRequest, @AuthenticationPrincipal user: UserDetails): ApiResponse<NoteResponse> {
        val note = service.createNote(req, user.username)
        return ApiResponse.success(NoteResponse(note.id, note.title, note.content, note.color, note.cluster, note.orderIndex))
    }
}