package ir.hamqadam.core.controller

import ir.hamqadam.core.dto.common.ApiResponse
import ir.hamqadam.core.service.BaseService
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*

/**
 * A generic base controller providing standard REST endpoints for CRUD operations.
 */
abstract class BaseController<T : Any, ID : Any, DTO : Any>(
    private val service: BaseService<T, ID>,
    private val toDto: (T) -> DTO // Function to convert entity to DTO
) {
    @GetMapping("/{id}")
    open fun getById(@PathVariable id: ID): ResponseEntity<ApiResponse<DTO>> {
        val entity = service.findById(id)
        return ResponseEntity.ok(ApiResponse.success(toDto(entity)))
    }

    @GetMapping
    open fun getAll(): ResponseEntity<ApiResponse<List<DTO>>> {
        val entities = service.findAll().map(toDto)
        return ResponseEntity.ok(ApiResponse.success(entities))
    }

    @DeleteMapping("/{id}")
    open fun delete(@PathVariable id: ID): ResponseEntity<ApiResponse<Nothing>> {
        service.delete(id)
        return ResponseEntity.noContent().build()
    }

    // Create and Update are usually specific to the entity, so they are often implemented in the subclass.
}