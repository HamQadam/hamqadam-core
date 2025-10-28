package ir.hamqadam.core.features.information.repository

import ir.hamqadam.core.features.information.model.Form
import ir.hamqadam.core.features.information.model.FormSubmission
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FormSubmissionRepository : JpaRepository<FormSubmission, UUID> {
    fun findByFormOrderByCreatedAtDesc(form: Form): List<FormSubmission>
}