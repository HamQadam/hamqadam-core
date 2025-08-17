package ir.hamqadam.core.repository.workflow

import ir.hamqadam.core.model.workflow.Timeline
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TimelineRepository : JpaRepository<Timeline, UUID>