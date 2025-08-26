package ir.hamqadam.core.repository.information

import ir.hamqadam.core.model.information.Form
import ir.hamqadam.core.model.information.FormSubmission
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FormSubmissionRepository : JpaRepository<FormSubmission, UUID> {
    fun findByFormOrderByCreatedAtDesc(form: Form): List<FormSubmission>
}