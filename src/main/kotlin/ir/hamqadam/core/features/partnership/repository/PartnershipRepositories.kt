package ir.hamqadam.core.features.partnership.repository

import ir.hamqadam.core.features.partnership.model.*
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface PartnershipRepository : JpaRepository<Partnership, Long>

interface EquityRepository : JpaRepository<Equity, Long> {
    fun findByVentureId(ventureId: Long): List<Equity>
}

interface CommitmentRepository : JpaRepository<Commitment, Long> {
    fun findAllByMemberId(memberId: UUID): List<Commitment>
    fun findAllByStatus(status: CommitmentStatus): List<Commitment>
}

interface AllocationRepository : JpaRepository<Allocation, Long> {
    fun findByCommitmentId(commitmentId: Long): List<Allocation>
    fun findByMemberId(memberId: UUID): List<Allocation>
}

interface RewardRepository : JpaRepository<Reward, Long> {
    fun findByVentureId(ventureId: Long): List<Reward>
}