package ir.hamqadam.core.features.communication.repository

import ir.hamqadam.core.features.communication.model.Question
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID
interface QuestionRepository : JpaRepository<Question, UUID>
