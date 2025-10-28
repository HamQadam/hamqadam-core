package ir.hamqadam.core.features.auth.repository

import ir.hamqadam.core.features.auth.model.VerificationToken
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface VerificationTokenRepository : JpaRepository<VerificationToken, UUID> {
    fun findByToken(token: String): Optional<VerificationToken>
}