package ir.hamqadam.core.features.rbac.repository

import ir.hamqadam.core.features.rbac.model.Role
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface RoleRepository : JpaRepository<Role, UUID> {
    fun findByName(name: String): Optional<Role>
}