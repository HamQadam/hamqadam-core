package ir.hamqadam.core.features.financial.repository

import ir.hamqadam.core.features.financial.model.Expense
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ExpenseRepository : JpaRepository<Expense, UUID>