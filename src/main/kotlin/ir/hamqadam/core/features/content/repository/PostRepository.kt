package ir.hamqadam.core.features.content.repository

import ir.hamqadam.core.features.content.model.Post
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PostRepository : JpaRepository<Post, UUID>