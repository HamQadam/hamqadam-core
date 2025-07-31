package ir.hamqadam.core.repository

import ir.hamqadam.core.model.content.Post
import ir.hamqadam.core.model.financial.Budget
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID
interface PostRepository : JpaRepository<Post, UUID>
