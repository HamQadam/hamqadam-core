package ir.hamqadam.core.features.gamification.repository

import ir.hamqadam.core.features.gamification.model.Kudos
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface KudosRepository : JpaRepository<Kudos, UUID>