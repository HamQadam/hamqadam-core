package ir.hamqadam.core.features.identity.repository

import ir.hamqadam.core.features.identity.model.Team
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamRepository : JpaRepository<Team, UUID> {
    fun existsByHandle(handle: String): Boolean
}