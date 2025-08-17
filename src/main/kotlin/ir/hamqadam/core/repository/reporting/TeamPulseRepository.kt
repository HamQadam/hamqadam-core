package ir.hamqadam.core.repository.reporting

import ir.hamqadam.core.model.reporting.TeamPulse
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamPulseRepository : JpaRepository<TeamPulse, UUID>