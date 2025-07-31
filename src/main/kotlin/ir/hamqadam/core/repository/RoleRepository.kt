package ir.hamqadam.core.repository

import ir.hamqadam.core.model.rbac.Role
import ir.hamqadam.core.model.workflow.Task
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID
interface RoleRepository : JpaRepository<Role, UUID> {
    fun findByName(name: String): Optional<Role>
}