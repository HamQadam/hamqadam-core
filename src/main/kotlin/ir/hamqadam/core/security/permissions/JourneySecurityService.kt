package ir.hamqadam.core.security.permissions

import ir.hamqadam.core.features.journey.service.JourneyService
import org.springframework.stereotype.Service
import java.util.UUID

@Service("journeySecurityService")
class JourneySecurityService(
    private val journeyService: JourneyService
) {
    fun isMember(journeyId: UUID, username: String?): Boolean {
        if (username == null) return false
        val journey = journeyService.findById(journeyId)
        return journey.members.any { it.user.email == username }
    }
}