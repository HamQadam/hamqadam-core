package ir.hamqadam.core.features.workflow.repository

import ir.hamqadam.core.features.workflow.model.Phase
import ir.hamqadam.core.features.workflow.model.Sprint
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PhaseRepository : JpaRepository<Phase, UUID>