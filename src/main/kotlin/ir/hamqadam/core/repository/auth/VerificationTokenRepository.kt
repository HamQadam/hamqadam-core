package ir.hamqadam.core.repository.auth

import ir.hamqadam.core.model.auth.VerificationToken
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface VerificationTokenRepository : JpaRepository<VerificationToken, UUID> {
    fun findByToken(token: String): Optional<VerificationToken>
}