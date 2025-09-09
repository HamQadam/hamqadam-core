package ir.hamqadam.core.service.infrastructure

import ir.hamqadam.core.dto.infra.*
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.infrastructure.*
import ir.hamqadam.core.model.journey.Journey
import ir.hamqadam.core.repository.infrastructure.DomainRepository
import ir.hamqadam.core.repository.infrastructure.InfrastructureRepository
import ir.hamqadam.core.repository.infrastructure.RepositoryRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
class InfrastructureService(
    private val infraRepository: InfrastructureRepository,
    private val domainRepository: DomainRepository,
    private val repositoryRepository: RepositoryRepository,
) {

    // --- Infrastructure Management ---

    @Transactional
    fun createInfrastructure(request: InfraCreationRequestDTO, owner: User): Infrastructure {
        if (infraRepository.findByHandle(request.handle).isPresent) {
            throw BadRequestException("infra.handle.exists")
        }
        val infra = Infrastructure(
            handle = request.handle,
            name = request.name,
            owner = owner
        )
        return infraRepository.save(infra)
    }


    @Transactional
    fun createInfrastructureForJourney(handle: String, name: String, owner: User, journey: Journey): Infrastructure {
        // ✨ مرحله ۱: آبجکت Infrastructure را بساز
        val newInfra = Infrastructure(
            handle = handle,
            name = name,
            owner = owner
        )

        // ✨ مرحله ۲: رابطه دوطرفه را برقرار کن
        // با استفاده از متد کمکی که در انتیتی Journey تعریف کردیم، هر دو آبجکت همگام می‌شوند
        journey.linkInfrastructure(newInfra)

        // ✨ مرحله ۳: زیرساخت را ذخیره کن (به دلیل Cascade، نیازی به ذخیره مجدد Journey نیست)
        val savedInfra = infraRepository.save(newInfra)

        // ✨ مرحله ۴: دامنه پیش‌فرض را ایجاد و اضافه کن
        addDomain(
            infra = savedInfra,
            domainName = handle,
            isPrimary = true
        )

        return savedInfra
    }

    fun getInfraById(infraId: UUID): Infrastructure {
        return infraRepository.findById(infraId).orElseThrow { ResourceNotFoundException("infra.notFound", "infrastructure", infraId) }
    }

    @Transactional
    fun updateInfrastructure(infraId: UUID, request: InfraUpdateRequestDTO): Infrastructure {
        val infra = getInfraById(infraId)
        infra.name = request.name
        infra.updatedAt = Instant.now()
        return infraRepository.save(infra)
    }

    @Transactional
    fun deleteInfrastructure(infraId: UUID) {
        val infra = getInfraById(infraId)
        if (infra.status == InfrastructureStatus.RUNNING) {
            throw BadRequestException("infra.delete.isRunning")
        }
        infraRepository.delete(infra)
    }

    // --- Domain Management ---
    fun checkDomainExistence(domainName: String): Boolean {
        // به سادگی در ریپازیتوری دامنه‌ها جستجو می‌کنیم
        return domainRepository.findByDomainName(domainName).isPresent
    }

    @Transactional
    fun addDomain(infraId: UUID, request: DomainRequestDTO): Infrastructure {
        // مرحله ۱: بررسی می‌کنیم که دامنه در کل سیستم موجود نباشد
        if (checkDomainExistence(request.domainName)) {
            // اگر موجود بود، یک خطای واضح به کاربر برمی‌گردانیم
            throw BadRequestException("infra.domain.alreadyExists")
        }

        val infra = getInfraById(infraId)
        if (domainRepository.findByDomainName(request.domainName).isPresent) {
            throw BadRequestException("infra.domain.alreadyExists")
        }
        val domain = Domain(
            domainName = request.domainName,
            isPrimary = request.isPrimary,
            infrastructure = infra
        )
        infra.domains.add(domain)
        return infraRepository.save(infra)
    }

    @Transactional
    fun addDomain(infra: Infrastructure, domainName: String, isPrimary: Boolean) {
        // چک کردن اینکه دامنه قبلا وجود نداشته باشد
        if (domainRepository.findByDomainName(domainName).isPresent) {
            throw BadRequestException("infra.domain.alreadyExists")
        }
        val domain = Domain(
            domainName = domainName,
            isPrimary = isPrimary,
            infrastructure = infra
        )
        infra.domains.add(domain)
        // به لطف @Transactional نیازی به save صریح نیست، مگر اینکه بخواهیم آبجکت را برگردانیم
    }

    @Transactional
    fun removeDomain(infraId: UUID, domainId: UUID): Infrastructure {
        val infra = getInfraById(infraId)
        val domain = infra.domains.find { it.id == domainId }
            ?: throw ResourceNotFoundException("infra.domain.notFoundInInfra", "infrastructure_domain", domainId)
        infra.domains.remove(domain)
        return infraRepository.save(infra)
    }

    // --- Repository Management ---

    @Transactional
    fun addRepository(infraId: UUID, request: RepositoryRequestDTO): Infrastructure {
        val infra = getInfraById(infraId)
        // You might want to prevent adding duplicate repository URLs
        if (infra.repositories.any { it.url == request.url }) {
            throw BadRequestException("infra.repo.alreadyExists")
        }
        val repository = GitRepository(
            url = request.url,
            type = request.type,
            branch = request.branch,
            infrastructure = infra
        )
        infra.repositories.add(repository)
        return infraRepository.save(infra)
    }

    @Transactional
    fun removeRepository(infraId: UUID, repoId: UUID): Infrastructure {
        val infra = getInfraById(infraId)
        val repo = infra.repositories.find { it.id == repoId }
            ?: throw ResourceNotFoundException("infra.repo.notFoundInInfra", "git_repository", repoId)
        infra.repositories.remove(repo)
        return infraRepository.save(infra)
    }

    // --- Lifecycle Management ---
    // NOTE: These are mock implementations. You need to integrate with your deployment system (e.g., Docker, K8s).

    @Transactional
    fun start(infraId: UUID): Infrastructure {
        val infra = getInfraById(infraId)
        if (infra.status == InfrastructureStatus.RUNNING) {
            throw BadRequestException("infra.already.running")
        }
        // TODO: Add real logic to start the service (e.g., call a CI/CD pipeline, Docker API)
        println("Starting infrastructure ${infra.handle}...")
        infra.status = InfrastructureStatus.RUNNING
        infra.updatedAt = Instant.now()
        return infraRepository.save(infra)
    }

    @Transactional
    fun stop(infraId: UUID): Infrastructure {
        val infra = getInfraById(infraId)
        if (infra.status == InfrastructureStatus.STOPPED) {
            throw BadRequestException("infra.already.stopped")
        }
        // TODO: Add real logic to stop the service
        println("Stopping infrastructure ${infra.handle}...")
        infra.status = InfrastructureStatus.STOPPED
        infra.updatedAt = Instant.now()
        return infraRepository.save(infra)
    }

    @Transactional
    fun restart(infraId: UUID): Infrastructure {
        val infra = getInfraById(infraId)
        // TODO: Add real logic to restart the service
        println("Restarting infrastructure ${infra.handle}...")
        infra.status = InfrastructureStatus.RESTARTING
        infra.updatedAt = Instant.now()
        // Simulate restart completion
        infra.status = InfrastructureStatus.RUNNING
        return infraRepository.save(infra)
    }

    // --- Log Service ---
    fun getLogs(infraId: UUID): String {
        getInfraById(infraId) // Ensure infra exists
        // TODO: Add real logic to fetch logs from a logging service (e.g., ELK, Loki, or `docker logs`)
        return "Fetching logs for infrastructure $infraId...\n[INFO] Service started.\n[DEBUG] Connection to DB established."
    }
}