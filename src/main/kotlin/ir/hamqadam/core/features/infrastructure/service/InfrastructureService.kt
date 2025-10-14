package ir.hamqadam.core.features.infrastructure.service

import ir.hamqadam.core.features.infrastructure.dto.DomainRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraCreationRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.InfraUpdateRequestDTO
import ir.hamqadam.core.features.infrastructure.dto.RepositoryRequestDTO
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.infrastructure.model.Domain
import ir.hamqadam.core.features.infrastructure.model.GitRepository
import ir.hamqadam.core.features.infrastructure.model.Infrastructure
import ir.hamqadam.core.features.infrastructure.model.InfrastructureStatus
import ir.hamqadam.core.features.infrastructure.repository.DomainRepository
import ir.hamqadam.core.features.infrastructure.repository.InfrastructureRepository
import ir.hamqadam.core.features.infrastructure.repository.RepositoryRepository
import ir.hamqadam.core.features.journey.model.Journey
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
class InfrastructureService(
    private val infraRepository: InfrastructureRepository,
    private val domainRepository: DomainRepository,
    private val repositoryRepository: RepositoryRepository,
) {
    @Transactional
    fun createInfrastructure(
        request: InfraCreationRequestDTO,
        owner: User,
    ): Infrastructure {
        if (infraRepository.findByHandle(request.handle) != null) {
            throw BadRequestException("infra.handle.exists")
        }

        return infraRepository.save(
            Infrastructure(
                handle = request.handle,
                name = request.name,
                owner = owner,
            ),
        )
    }

    fun checkDomainNameExists(domainName: String): Boolean = domainRepository.existsByDomainName(domainName)

    @Transactional
    fun createInfrastructureForJourney(
        handle: String,
        name: String,
        owner: User,
        journey: Journey,
    ): Infrastructure {
        val newInfra =
            Infrastructure(
                handle = handle,
                name = name,
                owner = owner,
            )

        journey.linkInfrastructure(newInfra)

        val savedInfra = infraRepository.save(newInfra)

        addDomain(
            infra = savedInfra,
            domainName = handle,
            isPrimary = true,
        )

        return savedInfra
    }

    fun findById(infraId: UUID): Infrastructure =
        infraRepository
            .findById(infraId)
            .orElseThrow { ResourceNotFoundException("infra.notFound", "infrastructure", infraId) }

    @Transactional
    fun updateInfrastructure(
        infraId: UUID,
        request: InfraUpdateRequestDTO,
    ): Infrastructure =
        findById(infraId)
            .apply {
                name = request.name
                updatedAt = java.time.Instant.now()
            }.also {
                infraRepository.save(it)
            }

    @Transactional
    fun deleteInfrastructure(infraId: UUID) =
        findById(infraId).also {
            if (it.status == InfrastructureStatus.RUNNING) {
                throw BadRequestException("infrastructure.delete.isRunning")
            }
            infraRepository.delete(it)
        }

    @Transactional
    fun addDomain(
        infraId: UUID,
        request: DomainRequestDTO,
    ): Infrastructure {
        // مرحله ۱: بررسی می‌کنیم که دامنه در کل سیستم موجود نباشد
        if (domainRepository.existsByDomainName(request.domainName)) {
            // اگر موجود بود، یک خطای واضح به کاربر برمی‌گردانیم
            throw BadRequestException("infra.domain.alreadyExists")
        }

        return findById(infraId)
            .apply {
                domains
                    .add(
                        Domain(
                            domainName = request.domainName,
                            isPrimary = request.isPrimary,
                            infrastructure = this,
                        ),
                    )
            }.also { infraRepository.save(it) }
    }

    @Transactional
    fun addDomain(
        infra: Infrastructure,
        domainName: String,
        isPrimary: Boolean,
    ) {
        if (domainRepository.existsByDomainName(domainName)) {
            throw BadRequestException("infra.domain.alreadyExists")
        }
        infra.apply {
            domains.add(
                Domain(
                    domainName = domainName,
                    isPrimary = isPrimary,
                    infrastructure = infra,
                ),
            )
        }
        // به لطف @Transactional نیازی به save صریح نیست، مگر اینکه بخواهیم آبجکت را برگردانیم
    }

    @Transactional
    fun removeDomain(
        infraId: UUID,
        domainId: UUID,
    ): Infrastructure =
        findById(infraId)
            .apply {
                domains
                    .find { it.id == domainId }
                    ?.also { domains.remove(it) }
                    ?: throw ResourceNotFoundException(
                        "infra.domain.notFoundInInfra",
                        "infrastructure_domain",
                        domainId,
                    )
            }.also { infraRepository.save(it) }

    // --- Repository Management ---

    @Transactional
    fun addRepository(
        infraId: UUID,
        request: RepositoryRequestDTO,
    ): Infrastructure {
        val infra = findById(infraId)
        // You might want to prevent adding duplicate repository URLs
        if (infra.repositories.any { it.url == request.url }) {
            throw BadRequestException("infra.repo.alreadyExists")
        }
        return infra
            .apply {
                repositories.add(
                    GitRepository(
                        url = request.url,
                        type = request.type,
                        branch = request.branch,
                        infrastructure = infra,
                    ),
                )
            }.also {
                infraRepository.save(infra)
            }
    }

    @Transactional
    fun removeRepository(
        infraId: UUID,
        repoId: UUID,
    ): Infrastructure {
        val infra = findById(infraId)
        val repo =
            infra.repositories.find { it.id == repoId }
                ?: throw ResourceNotFoundException("infra.repo.notFoundInInfra", "git_repository", repoId)
        infra.repositories.remove(repo)
        return infraRepository.save(infra)
    }

    // --- Lifecycle Management ---
    // NOTE: These are mock implementations. You need to integrate with your deployment system (e.g., Docker, K8s).

    @Transactional
    fun start(infraId: UUID): Infrastructure {
        val infra = findById(infraId)
        if (infra.status == InfrastructureStatus.RUNNING) {
            throw BadRequestException("infra.already.running")
        }
        // TODO: Add real logic to start the service (e.g., call a CI/CD pipeline, Docker API)
        return infra
            .apply {
                status = InfrastructureStatus.RUNNING
                updatedAt = java.time.Instant.now()
            }.also {
                infraRepository.save(it)
            }
    }

    @Transactional
    fun stop(infraId: UUID): Infrastructure {
        val infra = findById(infraId)
        if (infra.status == InfrastructureStatus.STOPPED) {
            throw BadRequestException("infra.already.stopped")
        }
        // TODO: Add real logic to stop the service
        return infra
            .apply {
                status = InfrastructureStatus.STOPPED
                updatedAt = java.time.Instant.now()
            }.also {
                infraRepository.save(infra)
            }
    }

    @Transactional
    fun restart(infraId: UUID): Infrastructure =
        findById(infraId)
            .apply {
                // TODO: Add real logic to restart the service
                status = InfrastructureStatus.RESTARTING
                updatedAt = java.time.Instant.now()

                // Simulate restart completion
                status = InfrastructureStatus.RUNNING
            }.also { infraRepository.save(it) }

    // --- Log Service ---
    fun getLogs(infraId: UUID): String {
        findById(infraId) // Ensure infra exists
        // TODO: Add real logic to fetch logs from a logging service (e.g., ELK, Loki, or `docker logs`)
        return "Fetching logs for infrastructure $infraId...\n[INFO] Service started.\n[DEBUG] Connection to DB established."
    }
}