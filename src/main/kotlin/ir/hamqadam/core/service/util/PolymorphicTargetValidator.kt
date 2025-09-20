package ir.hamqadam.core.service.util

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.repository.communication.QuestionRepository
import ir.hamqadam.core.repository.content.CommentRepository
import ir.hamqadam.core.repository.content.CourseRepository
import ir.hamqadam.core.repository.content.PostRepository
import ir.hamqadam.core.repository.identity.UserRepository
import ir.hamqadam.core.repository.workflow.ProjectRepository
import ir.hamqadam.core.repository.workflow.TaskRepository
import org.springframework.stereotype.Component
import java.util.*

@Component
class PolymorphicTargetValidator(
    private val postRepository: PostRepository,
    private val projectRepository: ProjectRepository,
    private val taskRepository: TaskRepository,
    private val commentRepository: CommentRepository,
    private val questionRepository: QuestionRepository,
    private val userRepository: UserRepository,
    private val courseRepository: CourseRepository,
) {
    fun validate(
        entityType: String, // TODO(Sealed class)
        entityId: UUID,
    ) {
        val exists =
            when (entityType.uppercase()) {
                "POST" -> postRepository.existsById(entityId)
                "PROJECT" -> projectRepository.existsById(entityId)
                "TASK" -> taskRepository.existsById(entityId)
                "COMMENT" -> commentRepository.existsById(entityId)
                "QUESTION" -> questionRepository.existsById(entityId)
                "USER" -> userRepository.existsById(entityId)
                "COURSE" -> courseRepository.existsById(entityId)
                // Add cases for every entity that can be a target
                else -> throw BadRequestException("Entity type '$entityType' is not supported as a target.")
            }
        if (!exists) {
            throw ResourceNotFoundException(entityType, "id", entityId)
        }
    }
}
