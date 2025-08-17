package ir.hamqadam.core.config

import ir.hamqadam.core.model.rbac.Permission
import ir.hamqadam.core.model.rbac.Role
import ir.hamqadam.core.repository.rbac.PermissionRepository
import ir.hamqadam.core.repository.rbac.RoleRepository
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

/**
 * A component that runs on application startup to seed the database with essential data,
 * such as permissions and roles. This ensures that the application has the necessary
 * RBAC structure to function correctly from the very beginning.
 */
@Component
class DataInitializer(
    private val permissionRepository: PermissionRepository,
    private val roleRepository: RoleRepository
) : CommandLineRunner {

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(DataInitializer::class.java)
    }

    @Transactional
    override fun run(vararg args: String?) {
        logger.info("Starting database initialization...")

        // 1. Create all necessary permissions
        val permissions = createPermissions(
            "project:create", "project:read", "project:update", "project:delete",
            "team:create", "team:read", "team:update", "team:delete",
            "team:manage_members",
            "financial:read", "financial:manage"
        )

        // 2. Create roles and assign permissions to them
        createRoleIfNotExists("USER", "Default role for all registered users", setOf(
            permissions.first { it.name == "project:read" }
        )) // project:read
        createRoleIfNotExists("ADMIN", "System administrator with all permissions", permissions.toSet())
        createRoleIfNotExists("TEAM_ADMIN", "Administrator of a specific team", setOf(
            permissions.first { it.name == "team:read" },
            permissions.first { it.name == "team:update" },
            permissions.first { it.name == "team:manage_members" }
        ))

        logger.info("Database initialization complete.")
    }


    private fun createPermissions(vararg names: String): Set<Permission> {
        val permissions = names.map { name ->
            // findByName() returns an Optional<Permission>
            // Use .orElseGet() to either get the existing permission
            // or create and save a new one if it doesn't exist.
            permissionRepository.findByName(name).orElseGet {
                permissionRepository.save(Permission(name = name))
            }
        }.toSet() // This will now correctly be a Set<Permission>

        logger.info("Ensured ${permissions.size} permissions exist.")
        return permissions
    }

    private fun createRoleIfNotExists(name: String, description: String, permissions: Set<Permission>) {
        // Use findByName which returns an Optional, then check if it's empty.
        if (roleRepository.findByName(name).isEmpty) {
            // 1. Create the Role entity with an EMPTY set of permissions first.
            val newRole = Role(
                name = name,
                description = description,
                permissions = mutableSetOf()
            )

            // 2. Save the Role. Now it exists in the database and is managed by JPA.
            val savedRole = roleRepository.save(newRole)

            // 3. Now, add the permissions to the managed entity.
            savedRole.permissions.addAll(permissions)

            // 4. Save again. This time, JPA knows the Role exists and will
            // correctly update the join table with the new permission links.
            roleRepository.save(savedRole)

            logger.info("Created role: {}", name)
        }
    }
}