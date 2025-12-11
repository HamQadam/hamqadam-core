package ir.hamqadam.core.features.atlas.model

import ir.hamqadam.core.features.identity.model.User
import jakarta.persistence.*
import java.util.UUID

@Entity
@Table(name = "knowledge_nodes")
class KnowledgeNode(
    @Id
    val id: UUID = UUID.randomUUID(),

    @Column(nullable = false)
    var title: String,

    @Column(columnDefinition = "TEXT")
    var contentBody: String? = null, // Markdown content

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "parent_id")
    var parent: KnowledgeNode? = null, // For hierarchy (Folder -> Page)

    @Enumerated(EnumType.STRING)
    val type: NodeType = NodeType.PAGE,

    @ManyToOne(fetch = FetchType.LAZY)
    val creator: User
)

enum class NodeType { SPACE, FOLDER, PAGE }