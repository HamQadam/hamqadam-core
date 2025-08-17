package ir.hamqadam.core.controller.dto.common

import com.fasterxml.jackson.annotation.JsonInclude
import ir.hamqadam.core.model.shared.I18nString

/**
 * A standardized, generic wrapper for all API responses.
 * This ensures that the client always receives a predictable JSON structure.
 *
 * @param T The type of the data payload.
 * @property isSuccess Indicates if the request was successful.
 * @property data The response payload. Only present for successful responses.
 * @property error The error details. Only present for failed responses.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiResponse<T>(
    val isSuccess: Boolean,
    val data: T?,
    val error: ApiError?
) {
    companion object {
        /**
         * Creates a successful API response.
         * @param data The payload to be returned.
         */
        fun <T> success(data: T): ApiResponse<T> {
            return ApiResponse(true, data, null)
        }

        /**
         * Creates a failed API response.
         * @param errorDetails The details of the error.
         */
        fun <T> failure(errorDetails: ApiError): ApiResponse<T> {
            return ApiResponse(false, null, errorDetails)
        }
    }
}

/**
 * Represents error details in a standardized API response.
 *
 * @property status The HTTP status code.
 * @property message A developer-friendly error message.
 * @property validationErrors A map of field-specific validation errors.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
data class ApiError(
    val status: Int,
    val message: String,
    val validationErrors: Map<String, String>? = null
)

data class UserSummaryDTO(
    val id: String,
    val fullName: I18nString,
    val profilePictureUrl: String?
)