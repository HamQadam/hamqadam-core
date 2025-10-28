package ir.hamqadam.core.features.infrastructure.model

import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "git_repositories")
class GitRepository(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var url: String, // e.g., "https://github.com/user/repo.git"

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    var type: RepositoryType = RepositoryType.GIT,

    @Column(nullable = false)
    var branch: String = "main",

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "infrastructure_id", nullable = false)
    val infrastructure: Infrastructure
)

enum class RepositoryType {
    GIT
}