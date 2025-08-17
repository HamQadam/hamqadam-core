package ir.hamqadam.core.model

import jakarta.persistence.*
import java.util.UUID

/**
 * A generic key-value store for application settings, scoped to different levels.
 * This is highly useful for feature flags, user preferences, or system configurations
 * without altering the database schema.
 */
@Entity
@Table(name = "settings", uniqueConstraints = [
    UniqueConstraint(columnNames = ["settingKey", "scope", "scopeId"])
])
class Setting(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    @Column(name = "settingKey", nullable = false)
    val key: String, // Example: "notifications.email.enabled"

    @Lob
    @Column(columnDefinition = "TEXT", nullable = false)
    val value: String, // Stored as a string, to be parsed by the application logic.

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    val scope: SettingScope, // The level at which this setting applies.

    /**
     * The ID of the entity corresponding to the scope.
     * For SYSTEM scope, this could be a predefined constant UUID.
     * For TEAM or PROJECT scope, this is the ID of that team or project.
     */
    @Column(nullable = false)
    val scopeId: UUID
)

enum class SettingScope {
    SYSTEM,
    USER,
    TEAM,
    PROJECT
}