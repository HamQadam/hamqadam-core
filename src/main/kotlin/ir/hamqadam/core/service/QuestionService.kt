package ir.hamqadam.core.service
import ir.hamqadam.core.controller.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.controller.dto.financial.ExpenseCreationRequest
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.financial.Expense
import ir.hamqadam.core.model.financial.ExpenseStatus
import ir.hamqadam.core.model.identity.User
import java.util.UUID

interface QuestionService {
    fun askQuestion(request: QuestionCreationRequest, asker: User): Question
}