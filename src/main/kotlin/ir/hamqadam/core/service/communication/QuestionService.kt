package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.communication.QuestionStatus
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.QuestionRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.BaseService
import ir.hamqadam.core.service.notification.NotificationManager
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class QuestionService(
    private val repository: QuestionRepository,
    private val userRepository: UserRepository,
    private val validator: PolymorphicTargetValidator,
    private val notificationManager: NotificationManager
) : BaseService<Question, UUID>(repository, "Question") {

    /**
     * Creates a new question, assigns it to a user, and notifies them.
     */
    fun askQuestion(request: QuestionCreationRequest, asker: User): Question {
        validator.validate(request.parentEntityType, request.parentEntityId)

        val assignee = userRepository.findById(request.assigneeId)
            .orElseThrow { ResourceNotFoundException("User", "id", request.assigneeId) }

        val question = Question(
            targetEntityType = request.parentEntityType.uppercase(),
            targetEntityId = request.parentEntityId,
            asker = asker,
            assignee = assignee,
            text = request.text,
            answerType = request.answerType,
            status = QuestionStatus.PENDING
        )

        val savedQuestion = repository.save(question)

        // Notify the assignee about the new question.
        // TODO: Use LocaleService for i18n message.
        val notificationMessage = ir.hamqadam.core.model.shared.I18nString("You have been asked a new question by ${asker.fullName.en}", "", null)
        notificationManager.notifyUser(assignee, notificationMessage, "/questions/${savedQuestion.id}")

        return savedQuestion
    }
}