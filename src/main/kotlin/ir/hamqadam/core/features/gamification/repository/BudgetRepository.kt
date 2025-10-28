package ir.hamqadam.core.features.gamification.repository

import ir.hamqadam.core.features.financial.model.Budget
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface BudgetRepository : JpaRepository<Budget, UUID>