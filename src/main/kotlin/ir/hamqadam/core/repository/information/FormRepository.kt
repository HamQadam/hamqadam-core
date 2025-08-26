package ir.hamqadam.core.repository

import ir.hamqadam.core.model.information.Form
import org.springframework.data.jpa.repository.JpaRepository
import java.util.Optional
import java.util.UUID

interface FormRepository : JpaRepository<Form, UUID> {
    fun findByFormKey(formKey: String): Optional<Form>
}