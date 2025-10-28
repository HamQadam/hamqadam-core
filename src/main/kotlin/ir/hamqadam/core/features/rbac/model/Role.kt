package ir.hamqadam.core.features.rbac.model

import jakarta.persistence.*
import java.util.UUID
import org.springframework.data.domain.Persistable

/**
 * Represents a role, which is a collection of permissions.
 * Roles bundle permissions together to be assigned to users.
 */
@Entity
@Table(name = "roles")
class Role(
    @Id
    @Column(name = "id", nullable = false)
    private val id: UUID = UUID.randomUUID(),

    @Column(name = "name", nullable = false, unique = true)
    var name: String,

    @Column(name = "description")
    var description: String,

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(
        name = "role_permissions",
        joinColumns = [JoinColumn(name = "role_id")],
        inverseJoinColumns = [JoinColumn(name = "permission_name")]
    )
    var permissions: MutableSet<Permission> = mutableSetOf()

) : Persistable<UUID> { // Implement Persistable with UUID as the ID type

    // This transient field will hold the state and won't be saved to the database.
    @Transient
    private var isNewObject: Boolean = true

    override fun getId(): UUID = id

    override fun isNew(): Boolean = isNewObject

    @PrePersist
    @PostLoad
    fun markNotNew() {
        this.isNewObject = false
    }
}