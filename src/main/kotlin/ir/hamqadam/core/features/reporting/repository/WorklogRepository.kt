package ir.hamqadam.core.features.reporting.repository

import ir.hamqadam.core.features.reporting.model.WorkLog
import org.springframework.data.jpa.repository.JpaRepository
import java.time.LocalDate
import java.util.UUID

interface WorklogRepository : JpaRepository<WorkLog, UUID> {
    fun findAllByUserIdAndLogDateAfter(userId: UUID, date: LocalDate): List<WorkLog>
}