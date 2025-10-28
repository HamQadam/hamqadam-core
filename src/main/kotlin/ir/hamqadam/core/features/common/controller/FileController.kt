package ir.hamqadam.core.features.common.controller

import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.features.auth.service.UserService
import ir.hamqadam.core.features.common.dto.ApiResponse
import ir.hamqadam.core.features.common.repository.FileRepository
import ir.hamqadam.core.features.common.service.FileStorageService
import ir.hamqadam.core.features.content.dto.DocumentResponseDTO
import ir.hamqadam.core.features.content.model.Document
import ir.hamqadam.core.mapper.toSummaryDTO
import ir.hamqadam.core.share.service.PolymorphicTargetValidator
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.ResponseEntity
import org.springframework.security.access.prepost.PreAuthorize
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.security.core.userdetails.UserDetails
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@RestController
@RequestMapping("/api/v1/files")
@Tag(name = "Files", description = "Endpoints for file uploading and downloading.")
@SecurityRequirement(name = "bearerAuth")
class FileController(
    private val fileStorageService: FileStorageService,
    private val fileRepository: FileRepository,
    private val userService: UserService,
    private val validator: PolymorphicTargetValidator,
) {
    @PostMapping("/upload")
    @PreAuthorize("isAuthenticated()") // For now, any authenticated user can upload
    @Operation(summary = "Upload a file and attach it to an entity", description = "Attach a file to a Project, Task, etc.")
    fun uploadFile(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("parentEntityType") parentEntityType: String,
        @RequestParam("parentEntityId") parentEntityId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<ApiResponse<DocumentResponseDTO>> {
        validator.validate(parentEntityType, parentEntityId)
        val uploader = userService.findByEmail(userDetails.username)
            ?: throw UnauthorizedException("auth.user.notFound")

        val storagePath = fileStorageService.storeFile(file, parentEntityType.lowercase())

        val fileEntity = Document(
            parentEntityId = parentEntityId,
            parentEntityType = parentEntityType.uppercase(),
            uploader = uploader,
            fileName = file.originalFilename ?: "untitled",
            fileUrl = storagePath,
            mimeType = file.contentType ?: "application/octet-stream",
            sizeInBytes = file.size,
        )
        fileRepository.save(fileEntity)

        val response = DocumentResponseDTO(
            id = fileEntity.id,
            fileName = fileEntity.fileName,
            fileUrl = "/api/v1/files/download/${fileEntity.id}", // Construct the download URL
            mimeType = fileEntity.mimeType,
            sizeInBytes = fileEntity.sizeInBytes,
            uploader = uploader.toSummaryDTO(),
            createdAt = fileEntity.createdAt
        )
        return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.success(response))
    }

    @GetMapping("/download/{fileId}")
    @Operation(summary = "Download a file", description = "Downloads the file content by its ID. Can be accessed by anyone with the link for simplicity, but can be secured later.")
    // No @PreAuthorize for now to allow public access via link
    fun downloadFile(@PathVariable fileId: UUID): ResponseEntity<Resource> {
        val fileEntity = fileRepository.findById(fileId)
            .orElseThrow { ResourceNotFoundException("File", "id", fileId) }

        val resource = fileStorageService.loadFileAsResource(fileEntity.fileUrl)

        return ResponseEntity.ok()
            .contentType(MediaType.parseMediaType(fileEntity.mimeType ?: "application/octet-stream"))
            .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"${fileEntity.fileName}\"")
            .body(resource)
    }
}