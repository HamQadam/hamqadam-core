package ir.hamqadam.core.service
import org.springframework.core.io.Resource
import org.springframework.web.multipart.MultipartFile
import java.nio.file.Path

interface FileStorageService {
    fun storeFile(file: MultipartFile, subDirectory: String): String
    fun loadFileAsResource(filePath: String): Resource
    fun deleteFile(filePath: String): Boolean
}