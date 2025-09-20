package ir.hamqadam.core.repository.infrastructure

import ir.hamqadam.core.model.infrastructure.Domain
import ir.hamqadam.core.model.infrastructure.GitRepository
import ir.hamqadam.core.model.infrastructure.Infrastructure
import org.springframework.data.jpa.repository.JpaRepository
import java.util.*

interface InfrastructureRepository : JpaRepository<Infrastructure, UUID> {
    fun findByHandle(handle: String): Infrastructure?

    fun existsByHandle(handle: String): Boolean
}

interface DomainRepository : JpaRepository<Domain, UUID> {
    fun findByDomainName(domainName: String): Domain?

    fun existsByDomainName(domainName: String): Boolean
}

interface RepositoryRepository : JpaRepository<GitRepository, UUID> // TODO(Good naming)
