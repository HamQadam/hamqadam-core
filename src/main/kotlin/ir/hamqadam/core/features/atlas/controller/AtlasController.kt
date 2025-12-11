package ir.hamqadam.core.features.atlas.controller

import ir.hamqadam.core.features.atlas.dto.NodeDto
import ir.hamqadam.core.features.atlas.model.KnowledgeNode
import ir.hamqadam.core.features.atlas.model.NodeType
import ir.hamqadam.core.features.atlas.repository.AtlasRepository
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/v1/atlas")
class AtlasController(
    private val repo: AtlasRepository,
    private val userService: UserService
) {

    @GetMapping("/roots")
    fun getRootSpaces(): ApiResponse<List<NodeDto>> {
        val roots = repo.findAllByParentIsNull().map {
            NodeDto(it.id, it.title, it.type, true)
        }
        return ApiResponse.success(roots)
    }

    @GetMapping("/{nodeId}/children")
    fun getChildren(@PathVariable nodeId: UUID): ApiResponse<List<NodeDto>> {
        val children = repo.findAllByParentId(nodeId).map {
            NodeDto(it.id, it.title, it.type, false) // Simplify check
        }
        return ApiResponse.success(children)
    }

    @PostMapping
    fun createNode(@RequestBody req: Map<String, String>, @AuthenticationPrincipal user: UserDetails): ApiResponse<String> {
        val creator = userService.findByEmail(user.username)!!
        val parentId = req["parentId"]?.let { UUID.fromString(it) }
        val parent = parentId?.let { repo.findById(it).orElse(null) }

        repo.save(KnowledgeNode(
            title = req["title"]!!,
            type = NodeType.valueOf(req["type"] ?: "PAGE"),
            parent = parent,
            creator = creator
        ))
        return ApiResponse.success("Created")
    }
}