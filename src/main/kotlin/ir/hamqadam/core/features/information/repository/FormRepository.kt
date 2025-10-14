package ir.hamqadam.core.features.information.repository

import ir.hamqadam.core.features.information.model.Form
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FormRepository : JpaRepository<Form, UUID> {
    fun findByFormKey(formKey: String): Form?
}