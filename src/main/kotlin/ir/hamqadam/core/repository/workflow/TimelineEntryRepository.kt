package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.TimelineEntry
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TimelineEntryRepository : JpaRepository<TimelineEntry, UUID>