package ir.hamqadam.core.repository

import ir.hamqadam.core.model.identity.Team
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface TeamRepository : JpaRepository<Team, UUID> {
    fun existsByHandle(handle: String): Boolean
}
