package ir.hamqadam.core.repository.gamification

import ir.hamqadam.core.model.financial.Budget
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface BudgetRepository : JpaRepository<Budget, UUID>