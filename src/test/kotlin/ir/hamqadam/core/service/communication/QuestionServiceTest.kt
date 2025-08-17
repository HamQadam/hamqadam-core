package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.communication.QuestionCreationRequest
import ir.hamqadam.core.model.communication.AnswerType
import ir.hamqadam.core.model.communication.Question
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.QuestionRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.service.notification.NotificationManager
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.extension.ExtendWith
import org.mockito.InjectMocks
import org.mockito.Mock
import org.mockito.junit.jupiter.MockitoExtension
import org.mockito.kotlin.*
import java.util.*

@ExtendWith(MockitoExtension::class)
class QuestionServiceTest {

    @Mock private lateinit var repository: QuestionRepository
    @Mock private lateinit var userRepository: UserRepository
    @Mock private lateinit var validator: PolymorphicTargetValidator
    @Mock private lateinit var notificationManager: NotificationManager

    @InjectMocks
    private lateinit var questionService: QuestionService

    @Test
    fun `askQuestion should create question and notify assignee`() {
        // ARRANGE
        val asker = User(id = UUID.randomUUID(), email = "asker@example.com", fullName = ir.hamqadam.core.model.shared.I18nString("Asker", "", ""))
        val assignee = User(id = UUID.randomUUID(), email = "assignee@example.com", fullName = ir.hamqadam.core.model.shared.I18nString("Assignee", "", ""))
        val taskId = UUID.randomUUID()
        val request = QuestionCreationRequest(
            parentEntityId = taskId,
            parentEntityType = "TASK",
            assigneeId = assignee.id,
            text = "Is this task completed?",
            answerType = AnswerType.BOOLEAN
        )

        doNothing().whenever(validator).validate("TASK", taskId)
        whenever(userRepository.findById(assignee.id)).thenReturn(Optional.of(assignee))
        whenever(repository.save(any<Question>())).thenAnswer { it.arguments[0] }

        // ACT
        questionService.askQuestion(request, asker)

        // ASSERT
        verify(notificationManager, times(1)).notifyUser(eq(assignee), any(), any())
    }
}