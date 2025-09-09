package ir.hamqadam.core.repository.identity

import ir.hamqadam.core.model.identity.Team
import ir.hamqadam.core.model.identity.TeamMember
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamMemberRepository : JpaRepository<TeamMember, UUID>