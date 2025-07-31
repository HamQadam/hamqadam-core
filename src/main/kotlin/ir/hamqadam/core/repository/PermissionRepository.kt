package ir.hamqadam.core.repository

import ir.hamqadam.core.model.rbac.Permission
import ir.hamqadam.core.model.workflow.Task
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID
interface PermissionRepository : JpaRepository<Permission, UUID> {
    fun findByName(name: String): Optional<Permission>
}