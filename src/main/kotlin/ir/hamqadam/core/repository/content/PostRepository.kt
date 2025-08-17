package ir.hamqadam.core.repository.content

import ir.hamqadam.core.model.content.Post
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PostRepository : JpaRepository<Post, UUID>