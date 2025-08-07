package ir.hamqadam.core.service

import ir.hamqadam.core.controller.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.QuestionRepository
import ir.hamqadam.core.repository.UserRepository
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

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
        validator.validate(request.parentEntityType, request.parentEntityId)

        val assignee =
            userRepository
                .findById(request.assigneeId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.assigneeId) }

        val question =
            Question(
//            parentEntityType = request.parentEntityType,
//            parentEntityId = request.parentEntityId,
                asker = asker,
                assignee = assignee,
                text = request.text,
                answerType = request.answerType,
                id = TODO(),
                answerValue = TODO(),
                status = TODO(),
                targetEntityId = TODO(),
                targetEntityType = TODO(),
                createdAt = TODO(),
                answeredAt = TODO(),
            )
        // TODO: Send notification to assignee
        return questionRepository.save(question)
    }
    // ... other methods like answerQuestion
}
