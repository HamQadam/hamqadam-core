package ir.hamqadam.core.service

import ir.hamqadam.core.exception.ResourceNotFoundException
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.transaction.annotation.Transactional
import java.util.*

/**
 * A generic base service providing standard CRUD operations.
 * @param T The entity type.
 * @param ID The primary key type of the entity.
 */
@Transactional
abstract class BaseService<T : Any, ID : Any>(
    private val repository: JpaRepository<T, ID>,
    private val entityName: String
) {
    open fun create(entity: T): T = repository.save(entity)

    @Transactional(readOnly = true)
    open fun findById(id: ID): T = repository.findById(id)
        .orElseThrow { ResourceNotFoundException(entityName, "id", id) }

    open fun update(id: ID, updatedEntity: T): T {
        if (!repository.existsById(id)) {
            throw ResourceNotFoundException(entityName, "id", id)
        }
        // In a real app, you'd use a mapper to update fields instead of replacing the object
        return repository.save(updatedEntity)
    }

    open fun delete(id: ID) {
        if (!repository.existsById(id)) {
            throw ResourceNotFoundException(entityName, "id", id)
        }
        repository.deleteById(id)
    }

    @Transactional(readOnly = true)
    open fun findAll(): List<T> = repository.findAll()
}