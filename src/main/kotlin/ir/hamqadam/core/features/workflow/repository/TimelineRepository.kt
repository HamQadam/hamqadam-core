package ir.hamqadam.core.features.workflow.repository

import ir.hamqadam.core.features.workflow.model.Timeline
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TimelineRepository : JpaRepository<Timeline, UUID>