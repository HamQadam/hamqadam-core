package ir.hamqadam.core.repository.content

import ir.hamqadam.core.model.content.Comment
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CommentRepository : JpaRepository<Comment, UUID>