package ir.hamqadam.core.features.rbac.repository

import ir.hamqadam.core.features.rbac.model.Permission
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface PermissionRepository : JpaRepository<Permission, UUID> {
    fun findByName(name: String): Optional<Permission>
}