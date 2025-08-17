package ir.hamqadam.core.repository.reporting

import ir.hamqadam.core.model.reporting.WorkLog
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface WorklogRepository : JpaRepository<WorkLog, UUID>