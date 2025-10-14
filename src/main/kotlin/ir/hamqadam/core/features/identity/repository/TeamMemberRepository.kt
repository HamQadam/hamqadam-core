package ir.hamqadam.core.features.identity.repository

import ir.hamqadam.core.features.identity.model.TeamMember
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TeamMemberRepository : JpaRepository<TeamMember, UUID>