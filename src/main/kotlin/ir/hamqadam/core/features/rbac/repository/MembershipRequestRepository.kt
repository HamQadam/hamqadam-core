package ir.hamqadam.core.features.rbac.repository

import ir.hamqadam.core.features.rbac.model.MembershipRequest
import ir.hamqadam.core.features.rbac.model.RequestStatus
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface MembershipRequestRepository : JpaRepository<MembershipRequest, UUID> {
    fun findByInviteeIdAndStatus(inviteeId: UUID, status: RequestStatus): List<MembershipRequest>
    // Add more queries as needed
}