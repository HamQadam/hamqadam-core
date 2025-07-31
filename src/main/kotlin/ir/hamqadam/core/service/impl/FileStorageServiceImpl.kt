package ir.hamqadam.core.service.impl

import ir.hamqadam.core.config.properties.FileStorageProperties
import ir.hamqadam.core.exception.FileStorageException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.service.FileStorageService
import jakarta.annotation.PostConstruct
import org.springframework.core.io.UrlResource
import org.springframework.stereotype.Service
import org.springframework.util.StringUtils
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Files
import java.nio.file.Path
import java.nio.file.Paths
import java.nio.file.StandardCopyOption
import java.util.UUID
import org.springframework.core.io.Resource

@Service
class FileStorageServiceImpl(
    private val fileStorageProperties: FileStorageProperties
) : FileStorageService {

    private val rootLocation: Path by lazy {
        Paths.get(fileStorageProperties.uploadDir).toAbsolutePath().normalize()
    }

    @PostConstruct
    fun init() {
        try {
            Files.createDirectories(rootLocation)
        } catch (ex: Exception) {
            throw FileStorageException("Could not create the upload directory!", ex)
        }
    }

    override fun storeFile(file: MultipartFile, subDirectory: String): String {
        val originalFilename = StringUtils.cleanPath(file.originalFilename ?: "file")
        if (originalFilename.contains("..")) {
            throw FileStorageException("Filename contains invalid path sequence: $originalFilename")
        }
        val extension = StringUtils.getFilenameExtension(originalFilename)
        val uniqueFilename = "${UUID.randomUUID()}.$extension"

        try {
            val targetDir = rootLocation.resolve(subDirectory).normalize()
            Files.createDirectories(targetDir)
            val destinationFile = targetDir.resolve(uniqueFilename)

            file.inputStream.use { inputStream ->
                Files.copy(inputStream, destinationFile, StandardCopyOption.REPLACE_EXISTING)
            }
            // Return the relative path to be stored in the database
            return Paths.get(subDirectory, uniqueFilename).toString()
        } catch (ex: Exception) {
            throw FileStorageException("Failed to store file $originalFilename", ex)
        }
    }

    override fun loadFileAsResource(filePath: String): Resource {
        try {
            val file = rootLocation.resolve(filePath).normalize()
            val resource = UrlResource(file.toUri())
            if (resource.exists() && resource.isReadable) {
                return resource
            } else {
                throw ResourceNotFoundException("File", "path", filePath)
            }
        } catch (ex: Exception) {
            throw ResourceNotFoundException("File", "path", filePath)
        }
    }

    override fun deleteFile(filePath: String): Boolean {
        return try {
            val file = rootLocation.resolve(filePath).normalize()
            Files.deleteIfExists(file)
        } catch (e: Exception) {
            false
        }
    }
}