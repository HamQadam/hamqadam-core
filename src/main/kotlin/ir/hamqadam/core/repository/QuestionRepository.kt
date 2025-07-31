package ir.hamqadam.core.repository

import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.content.Comment
import ir.hamqadam.core.model.financial.Budget
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID
interface QuestionRepository : JpaRepository<Question, UUID>
