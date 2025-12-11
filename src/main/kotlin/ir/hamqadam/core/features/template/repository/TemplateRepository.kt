package ir.hamqadam.core.features.template.repository

import ir.hamqadam.core.features.template.model.Template
import ir.hamqadam.core.features.template.model.TemplateType
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface TemplateRepository : JpaRepository<Template, UUID> {
    fun findAllByType(type: TemplateType): List<Template>
}