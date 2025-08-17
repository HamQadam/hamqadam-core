package ir.hamqadam.core.repository.gamification

import ir.hamqadam.core.model.gamification.Kudos
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface KudosRepository : JpaRepository<Kudos, UUID>