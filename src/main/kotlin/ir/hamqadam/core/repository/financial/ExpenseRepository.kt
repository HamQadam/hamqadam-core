package ir.hamqadam.core.repository.financial

import ir.hamqadam.core.model.financial.Expense
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface ExpenseRepository : JpaRepository<Expense, UUID>
