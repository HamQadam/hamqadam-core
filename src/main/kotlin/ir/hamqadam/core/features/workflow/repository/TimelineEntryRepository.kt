package ir.hamqadam.core.features.workflow.repository

import ir.hamqadam.core.features.workflow.model.TimelineEntry
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TimelineEntryRepository : JpaRepository<TimelineEntry, UUID>