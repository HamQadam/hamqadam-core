package ir.hamqadam.core.service

import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.dto.FormSubmissionRequestDTO
import ir.hamqadam.core.dto.FormSubmissionResponseDTO
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.model.information.FormSubmission
import ir.hamqadam.core.repository.FormRepository
import ir.hamqadam.core.repository.information.FormSubmissionRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class FormService(
    private val formRepository: FormRepository,
    private val formSubmissionRepository: FormSubmissionRepository,
    private val objectMapper: ObjectMapper,
) {
    fun submitForm(
        request: FormSubmissionRequestDTO,
        user: User?,
    ): FormSubmission {
        val form =
            formRepository
                .findByFormKey(request.formKey)
                ?: throw ResourceNotFoundException("Form", "key", request.formKey)

//        val formDataJson = objectMapper.writeValueAsString(request.formData)

        return formSubmissionRepository.save(
            FormSubmission(
                form = form,
                user = user,
                formData = request.formData,
            ),
        )
    }

    fun getSubmissions(formKey: String): List<FormSubmissionResponseDTO> {
        val form =
            formRepository
                .findByFormKey(formKey)
                ?: throw ResourceNotFoundException("Form", "key", formKey)

        return formSubmissionRepository.findByFormOrderByCreatedAtDesc(form).map {
            FormSubmissionResponseDTO(
                id = it.id,
                formKey = it.form.formKey,
                user = it.user?.toSummaryDTO(),
//                formData = objectMapper.readValue(it.formData),
                formData = it.formData,
                createdAt = it.createdAt,
            )
        }
    }
}
