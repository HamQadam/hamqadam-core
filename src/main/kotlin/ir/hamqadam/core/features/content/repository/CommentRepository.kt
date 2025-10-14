package ir.hamqadam.core.features.content.repository

import ir.hamqadam.core.features.content.model.Comment
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CommentRepository : JpaRepository<Comment, UUID>