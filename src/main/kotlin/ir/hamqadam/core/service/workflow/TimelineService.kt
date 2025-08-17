package ir.hamqadam.core.service.workflow

import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.workflow.Timeline
import ir.hamqadam.core.model.workflow.TimelineEntry
import ir.hamqadam.core.repository.workflow.TimelineEntryRepository
import ir.hamqadam.core.repository.workflow.TimelineRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.notification.NotificationManager
import org.springframework.stereotype.Service
import java.time.Instant
import java.util.UUID

@Service
class TimelineService(
    repository: TimelineRepository,
    private val timelineEntryRepository: TimelineEntryRepository,
    private val taskService: TaskService, // To fetch task details
    private val notificationManager: NotificationManager
) : BaseService<Timeline, UUID>(repository, "Timeline") {

    fun addEntryToTimeline(timelineId: UUID, entryEntityType: String, entryEntityId: UUID, user: User): TimelineEntry {
        val timeline = findById(timelineId)

        // Example: Add a Task to the timeline
        val titleOverride = if(entryEntityType.equals("TASK", true)) {
            taskService.findById(entryEntityId).title.en // Get task title
        } else {
            "New Timeline Entry"
        }

        val entry = TimelineEntry(
            timeline = timeline,
            entryEntityType = entryEntityType.uppercase(),
            entryEntityId = entryEntityId,
            titleOverride = titleOverride,
            startTime = Instant.now(),
            endTime = null,
            // startTime and endTime would be set based on the entity
        )
        val savedEntry = timelineEntryRepository.save(entry)

        // Example: Create a notification when something is added to a timeline
        // notificationManager.notifyUser(user, I18nString(en="New item added to your timeline!", ...), "/timelines/${timeline.id}")

        return savedEntry
    }
}