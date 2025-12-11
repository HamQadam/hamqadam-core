package ir.hamqadam.core.features.partnership.repository

import ir.hamqadam.core.features.partnership.model.Profit
import org.springframework.data.jpa.repository.JpaRepository

interface ProfitRepository: JpaRepository<Profit, Long>