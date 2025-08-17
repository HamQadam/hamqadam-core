package ir.hamqadam.core.repository.communication

import ir.hamqadam.core.model.communication.Question
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID
interface QuestionRepository : JpaRepository<Question, UUID>
