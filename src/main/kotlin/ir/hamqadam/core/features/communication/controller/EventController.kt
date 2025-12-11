package ir.hamqadam.core.features.communication.controller

import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.communication.dto.EventRequest
import ir.hamqadam.core.features.communication.dto.EventResponse
import ir.hamqadam.core.features.communication.model.Event
import ir.hamqadam.core.features.communication.repository.EventRepository
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

// --- Controller ---
@RestController
@RequestMapping("/api/v1/events")
class EventController(
    private val eventRepository: EventRepository,
    private val userService: UserService
) {

    @GetMapping
    fun getMyEvents(@AuthenticationPrincipal userDetails: UserDetails): ApiResponse<List<EventResponse>> {
        val user = userService.findByEmail(userDetails.username)!!
        val events = eventRepository.findAllByCreatorId(user.id).map {
            EventResponse(it.id, it.title, it.description, it.startTime, it.endTime, it.location)
        }
        return ApiResponse.success(events)
    }

    @PostMapping
    fun createEvent(@RequestBody req: EventRequest, @AuthenticationPrincipal userDetails: UserDetails): ApiResponse<EventResponse> {
        val user = userService.findByEmail(userDetails.username)!!
        val event = eventRepository.save(
            Event(
                title = req.title,
                description = req.description,
                startTime = req.startTime,
                endTime = req.endTime,
                location = req.location,
                creator = user
            )
        )
        return ApiResponse.success(EventResponse(event.id, event.title, event.description, event.startTime, event.endTime, event.location))
    }
}