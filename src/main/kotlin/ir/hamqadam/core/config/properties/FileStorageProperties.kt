package ir.hamqadam.core.config.properties

import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.context.annotation.Configuration

/**
 * Maps properties under the `hamqadam.file-storage` prefix to a typed object.
 * This provides a structured and type-safe way to manage file storage settings.
 */
@Configuration
@ConfigurationProperties(prefix = "hamqadam.file-storage")
data class FileStorageProperties(
    // The directory where uploaded files will be stored.
    var uploadDir: String = "./uploads" // A default value
)