package ir.hamqadam.core.repository.infrastructure

import ir.hamqadam.core.model.infrastructure.Domain
import ir.hamqadam.core.model.infrastructure.GitRepository
import ir.hamqadam.core.model.infrastructure.Infrastructure
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface InfrastructureRepository : JpaRepository<Infrastructure, UUID> {
    fun findByHandle(handle: String): Optional<Infrastructure>
}

interface DomainRepository : JpaRepository<Domain, UUID> {
    fun findByDomainName(domainName: String): Optional<Domain>
}

interface RepositoryRepository : JpaRepository<GitRepository, UUID> {
    // You can add custom query methods here if needed
}