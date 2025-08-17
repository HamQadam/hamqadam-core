package ir.hamqadam.core.repository.identity

import ir.hamqadam.core.model.identity.Team
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamRepository : JpaRepository<Team, UUID> {
    fun existsByHandle(handle: String): Boolean
}