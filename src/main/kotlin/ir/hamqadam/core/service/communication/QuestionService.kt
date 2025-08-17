package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.communication.QuestionStatus
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.QuestionRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant

@Service
@Transactional
class QuestionService(
    private val questionRepository: QuestionRepository,
    private val userRepository: UserRepository,
    private val validator: PolymorphicTargetValidator,
) {
    fun askQuestion(
        request: QuestionCreationRequest,
        asker: User,
    ): Question {
        // Validate the target entity exists
        validator.validate(request.parentEntityType, request.parentEntityId)

        val assignee =
            userRepository
                .findById(request.assigneeId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.assigneeId) }

        val question =
            Question(
                targetEntityType = request.parentEntityType.uppercase(),
                targetEntityId = request.parentEntityId,
                asker = asker,
                assignee = assignee,
                text = request.text,
                answerType = request.answerType,
                status = QuestionStatus.PENDING,
                createdAt = Instant.now()
            )

        // TODO: Send a notification to the assignee about the new question.
        return questionRepository.save(question)
    }
    // ... other methods like answerQuestion would be implemented here
}