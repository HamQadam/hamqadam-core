package ir.hamqadam.core.config


import ir.hamqadam.core.features.gamification.model.Badge
import ir.hamqadam.core.features.gamification.repository.BadgeRepository
import ir.hamqadam.core.features.gamification.repository.UserBadgeRepository
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.information.model.Form
import ir.hamqadam.core.features.information.repository.FormRepository
import ir.hamqadam.core.features.rbac.model.Permission
import ir.hamqadam.core.features.rbac.model.Role
import ir.hamqadam.core.features.rbac.model.RoleAssignment
import ir.hamqadam.core.features.rbac.repository.PermissionRepository
import ir.hamqadam.core.features.rbac.repository.RoleAssignmentRepository
import ir.hamqadam.core.features.rbac.repository.RoleRepository
import ir.hamqadam.core.share.model.AssignmentScope
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import org.springframework.boot.CommandLineRunner
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional

@Component
class DataInitializer(
    private val permissionRepository: PermissionRepository,
    private val roleRepository: RoleRepository,
    private val roleAssignmentRepository: RoleAssignmentRepository,
    private val formRepository: FormRepository, // Inject FormRepository
    private val userRepository: UserRepository,
    private val badgeRepository: BadgeRepository,
) : CommandLineRunner {

    companion object {
        private val logger: Logger = LoggerFactory.getLogger(DataInitializer::class.java)
    }

    @Transactional
    override fun run(vararg args: String?) {
        logger.info("Starting database initialization for RBAC...")

        // 1. Create all necessary permissions with more granularity
        val permissions = createPermissions(
            // User & System Permissions
            "admin:access",       // Access to admin panel
            "user:read",          // View user profiles

            // Project Permissions
            "project:create", "project:read", "project:update", "project:delete",
            "project:manage_members",

            // Team Permissions
            "team:create", "team:read", "team:update", "team:delete",
            "team:manage_members",

            // Task Permissions
            "task:create", "task:assign", "task:update_status",

            // Financial Permissions
            "expense:create", "expense:read", "expense:approve", "expense:reject",

            // Admin Permissions
            "admin:access", "admin:read", "admin:update", "admin:delete", "admin:manage_members",
        )

        // 2. Create roles and assign permissions to them
        val userPermissions = setOf(
            permissions.first { it.name == "project:read" },
            permissions.first { it.name == "team:read" },
            permissions.first { it.name == "user:read" },
            permissions.first { it.name == "expense:create" }
        )
        createRoleIfNotExists("USER", "Default role for all registered users", userPermissions)

        val projectAdminPermissions = permissions.filter { it.name.startsWith("project:") || it.name.startsWith("task:") }.toSet()
        createRoleIfNotExists("PROJECT_ADMIN", "Administrator of a specific project", projectAdminPermissions)

        val teamAdminPermissions = permissions.filter { it.name.startsWith("team:") }.toSet()
        createRoleIfNotExists("TEAM_ADMIN", "Administrator of a specific team", teamAdminPermissions)

        // System Admin gets all permissions
        createRoleIfNotExists("ADMIN", "System administrator with all permissions", permissions.toSet())

        val admin = userRepository.findByEmail("mahdighorbanimq@gmail.com")
        val adminRole = roleRepository.findByName("ADMIN")
        if (admin != null && adminRole.isPresent && !roleAssignmentRepository.existsByUserAndScopeAndScopeIdAndRoleName(
            admin,
            scope = AssignmentScope.SYSTEM,
            null,
            "ADMIN"

        )) {
            roleAssignmentRepository.save(RoleAssignment(
                user = admin,
                role = adminRole.get(),
                scope = AssignmentScope.SYSTEM,
            ))
        }


        logger.info("RBAC initialization complete.")



        logger.info("Initializing dynamic forms...")
        createFormIfNotExists("hamaqaz-registration", "Hamaqaz Registration Form")
        createFormIfNotExists("hamaqaz-professionals", "Hamaqaz Professionals Application")
        createFormIfNotExists("feedback", "User Feedback Form")
        createFormIfNotExists("join", "Join Our Team Form")
        createFormIfNotExists("simple-registration", "Simple Registration Form")
        logger.info("Form initialization complete.")



        logger.info("Initializing Badges...")
        if (badgeRepository.findByName("CENTURION").isEmpty) {
            badgeRepository.save(Badge(
                name = "CENTURION",
                description = "Earned 100 points in the system.",
                iconUrl = "/assets/badges/centurion.png"
            ))
        }
        if (badgeRepository.findByName("TASK_MASTER").isEmpty) {
            badgeRepository.save(Badge(
                name = "TASK_MASTER",
                description = "Completed 50 tasks.",
                iconUrl = "/assets/badges/task_master.png"
            ))
        }
    }

    private fun createFormIfNotExists(key: String, title: String) {
        if (formRepository.findByFormKey(key) == null) {
            formRepository.save(Form(formKey = key, title = title))
            logger.info("Created form: {}", key)
        }
    }

    // createPermissions and createRoleIfNotExists methods remain the same
    private fun createPermissions(vararg names: String): Set<Permission> {
        val permissions = names.map { name ->
            permissionRepository.findByName(name).orElseGet {
                permissionRepository.save(Permission(name = name))
            }
        }.toSet()

        logger.info("Ensured ${permissions.size} permissions exist.")
        return permissions
    }

    private fun createRoleIfNotExists(name: String, description: String, permissions: Set<Permission>) {
        if (roleRepository.findByName(name).isEmpty) {
            val newRole = Role(
                name = name,
                description = description,
                permissions = mutableSetOf()
            )
            val savedRole = roleRepository.save(newRole)
            savedRole.permissions.addAll(permissions)
            roleRepository.save(savedRole)
            logger.info("Created role: {}", name)
        }
    }
}