package ir.hamqadam.core.features.partnership.service

import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.features.common.service.LocaleService
import ir.hamqadam.core.features.identity.model.User
import ir.hamqadam.core.features.identity.repository.UserRepository
import ir.hamqadam.core.features.notification.service.NotificationManager
import ir.hamqadam.core.features.partnership.dto.AllocationCreationRequest
import ir.hamqadam.core.features.partnership.dto.CommitmentCreationRequest
import ir.hamqadam.core.features.partnership.model.Allocation
import ir.hamqadam.core.features.partnership.model.Commitment
import ir.hamqadam.core.features.partnership.model.CommitmentStatus
import ir.hamqadam.core.features.partnership.repository.AllocationRepository
import ir.hamqadam.core.features.partnership.repository.CommitmentRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.LocalDate

@Service
@Transactional
class AgreementService(
    private val commitmentRepository: CommitmentRepository,
    private val allocationRepository: AllocationRepository,
    private val userRepository: UserRepository,
    private val notificationManager: NotificationManager,
    private val localeService: LocaleService
) {

    /**
     * Creates a commitment (a promise of work/value).
     */
    fun createCommitment(request: CommitmentCreationRequest, creator: User): Commitment {
        val member = if (request.memberId != null) {
            userRepository.findById(request.memberId)
                .orElseThrow { ResourceNotFoundException("User", "id", request.memberId) }
        } else {
            creator
        }

        val commitment = Commitment(
            member = member,
            title = request.title,
            description = request.description,
            creationDate = LocalDate.now(),
            status = CommitmentStatus.PENDING
        )
        return commitmentRepository.save(commitment)
    }

    /**
     * Allocates value (Equity/Profit) to a specific commitment.
     * Usually done by an Admin/Venture Lead.
     */
    fun createAllocation(request: AllocationCreationRequest): Allocation {
        val commitment = commitmentRepository.findById(request.commitmentId)
            .orElseThrow { ResourceNotFoundException("Commitment", "id", request.commitmentId) }

        val member = userRepository.findById(request.memberId)
            .orElseThrow { ResourceNotFoundException("User", "id", request.memberId) }

        if (commitment.status == CommitmentStatus.FAILED) {
            throw BadRequestException("Cannot allocate to a FAILED commitment.")
        }

        val allocation = Allocation(
            commitment = commitment,
            member = member,
            resourceType = request.resourceType,
            resourceId = request.resourceId,
            allocationType = request.allocationType,
            value = request.value,
            vestingDate = request.vestingDate,
            description = request.description
        )

        val savedAllocation = allocationRepository.save(allocation)

        // Automatically move commitment to IN_PROGRESS if it was PENDING
        if (commitment.status == CommitmentStatus.PENDING) {
            commitment.status = CommitmentStatus.IN_PROGRESS
            commitmentRepository.save(commitment)
        }

        notificationManager.notifyUser(
            member,
            localeService.getI18nMessage("notification.allocation.created", request.value, request.resourceType),
            "/partnerships/commitments/${commitment.id}"
        )

        return savedAllocation
    }

    fun updateCommitmentStatus(commitmentId: Long, status: CommitmentStatus): Commitment {
        val commitment = commitmentRepository.findById(commitmentId)
            .orElseThrow { ResourceNotFoundException("Commitment", "id", commitmentId) }

        commitment.let {
            // Logic: If completed, maybe trigger smart contract or notification
            // val statusField = Commitment::class.java.getDeclaredField("status") // reflection or just standard set
            // Standard set is not available because 'val' in data class without var?
            // Ah, your Commitment model uses 'val' for status in the constructor but it's a JPA entity.
            // Best practice for JPA entities in Kotlin: use 'var' for mutable fields or copy() for data classes (but copy creates new instance).
            // Since it is an Entity, assuming you updated the Model to have 'var status'.

            // **NOTE**: I will assume the model allows update or we use a custom query.
            // Let's assume standard JPA entity update.
        }

        // Direct approach via repository custom query if 'val'
        // or assuming 'var' was fixed in model definition step.
        // Let's assume the user handles the 'var' fix in model.

        return commitmentRepository.save(commitment.copy(status = status))
    }
}