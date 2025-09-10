package ir.hamqadam.core.service.security

import ir.hamqadam.core.service.journey.JourneyService
import org.springframework.stereotype.Service
import java.util.UUID

@Service("journeySecurityService")
class JourneySecurityService(
    private val journeyService: JourneyService
) {
    fun isMember(journeyId: UUID, username: String?): Boolean {
        if (username == null) return false
        val journey = journeyService.getJourneyById(journeyId)
        return journey.members.any { it.user.email == username }
    }
}