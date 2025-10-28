package ir.hamqadam.core.features.infrastructure.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "infrastructure_domains")
class Domain(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false, unique = true)
    var domainName: String,

    @Column(nullable = false, unique = true)
    var route: String = "",

    @Column(nullable = false)
    var isPrimary: Boolean = false,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "infrastructure_id", nullable = false)
    val infrastructure: Infrastructure
)