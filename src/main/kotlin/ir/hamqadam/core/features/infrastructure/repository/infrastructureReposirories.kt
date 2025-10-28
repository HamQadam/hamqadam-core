package ir.hamqadam.core.features.infrastructure.repository

import ir.hamqadam.core.features.infrastructure.model.Domain
import ir.hamqadam.core.features.infrastructure.model.GitRepository
import ir.hamqadam.core.features.infrastructure.model.Infrastructure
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
