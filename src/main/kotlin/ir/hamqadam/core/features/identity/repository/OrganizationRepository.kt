package ir.hamqadam.core.features.identity.repository

import ir.hamqadam.core.features.identity.model.Organization
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface OrganizationRepository : JpaRepository<Organization, UUID> {
    fun existsByHandle(handle: String): Boolean
    fun findByHandle(handle: String): Organization?
    fun findAllByOwnerId(ownerId: UUID): List<Organization>
}