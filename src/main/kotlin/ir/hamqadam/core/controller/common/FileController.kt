package ir.hamqadam.core.controller.common

import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.exception.UnauthorizedException
import ir.hamqadam.core.model.content.Document
import ir.hamqadam.core.repository.common.FileRepository
import ir.hamqadam.core.service.common.FileStorageService
import ir.hamqadam.core.service.auth.UserService
import ir.hamqadam.core.service.util.PolymorphicTargetValidator
import jakarta.servlet.http.HttpServletRequest
import org.springframework.core.io.Resource
import org.springframework.http.HttpHeaders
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
@RequestMapping("/api/v1")
class FileController(
    private val fileStorageService: FileStorageService,
    private val fileRepository: FileRepository,
    private val userService: UserService,
    private val validator: PolymorphicTargetValidator,
) {
    @PostMapping("/files/upload")
    @PreAuthorize("isAuthenticated()")
    fun uploadFile(
        @RequestParam("file") file: MultipartFile,
        @RequestParam("parentEntityType") parentEntityType: String,
        @RequestParam("parentEntityId") parentEntityId: UUID,
        @AuthenticationPrincipal userDetails: UserDetails,
    ): ResponseEntity<*> {
        validator.validate(parentEntityType, parentEntityId)
        val uploader = userService.findByEmail(userDetails.username)

        if (uploader == null) {
            throw UnauthorizedException("User not found!")
        }
        val storagePath = fileStorageService.storeFile(file, parentEntityType.lowercase())

        val fileEntity =
            Document(
                // Use the renamed class
                parentEntityId = parentEntityId,
                parentEntityType = parentEntityType,
                uploader = uploader,
                fileName = file.originalFilename ?: "untitled",
                fileUrl = storagePath, // Assuming storeFile returns the URL
                mimeType = file.contentType ?: "application/octet-stream",
                sizeInBytes = file.size,
            )
        fileRepository.save(fileEntity)

        return ResponseEntity.ok(mapOf("fileId" to fileEntity.id, "filePath" to "/api/v1/files/${fileEntity.id}"))
    }

    @GetMapping("/files/{fileId}")
    fun downloadFile(
        @PathVariable fileId: UUID,
        request: HttpServletRequest,
    ): ResponseEntity<Resource> {
        val fileEntity = fileRepository.findById(fileId).orElseThrow { ResourceNotFoundException("File", "id", fileId) }
        val resource = fileStorageService.loadFileAsResource(fileEntity.fileUrl)

        return ResponseEntity
            .ok()
            .contentType(MediaType.parseMediaType(fileEntity.mimeType.orEmpty()))
            .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"${fileEntity.fileName}\"")
            .body(resource)
    }
}