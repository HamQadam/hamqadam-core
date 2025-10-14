package ir.hamqadam.core.features.reporting.repository

import ir.hamqadam.core.features.reporting.model.TeamPulse
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamPulseRepository : JpaRepository<TeamPulse, UUID>