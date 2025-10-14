package ir.hamqadam.core.features.rbac.model

import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.PostLoad
import jakarta.persistence.PrePersist
import jakarta.persistence.Table
import org.springframework.data.domain.Persistable

/**
 * Defines a single, granular permission in the system.
 * Permissions are the smallest unit of authority.
 * Example: "task:create", "team:add_member", "financial:approve_expense".
 */
@Entity
@Table(name = "permissions") // Good practice to explicitly name the table
class Permission(
    @Id
    val name: String

) : Persistable<String> {

    // This transient field will hold the state and won't be saved to the database.
    @Transient
    private var isNewObject: Boolean = true

    override fun getId(): String = name

    override fun isNew(): Boolean = isNewObject

    /**
     * This method is called by JPA before a new entity is saved.
     * It marks the object as "not new" after the first save.
     */
    @PrePersist
    /**
     * This method is called by JPA after an entity has been loaded from the database.
     * It marks the object as "not new".
     */
    @PostLoad
    fun markNotNew() {
        this.isNewObject = false
    }
}