package ir.hamqadam.core.model

import org.springframework.data.annotation.Id
import org.springframework.data.annotation.LastModifiedDate
import org.springframework.data.mongodb.core.mapping.Document
import org.springframework.data.mongodb.core.mapping.Field
import java.time.LocalDateTime

@Document(collection = "system_settings")
data class SystemSetting(
    @Id
    val key: String? = null, // The setting key, e.g., "site_name", "max_team_members"
    @Field("value")
    val value: String? = null, // The setting value, stored as String, to be cast as needed
    @Field("description")
    val description: Map<String?, String?>? = null, // i18n: Optional description of the setting
    @Field("type_hint")
    val typeHint: String? = null, // Optional: e.g., "STRING", "INTEGER", "BOOLEAN", "JSON_STRING"
    @LastModifiedDate
    @Field("last_updated_at")
    val lastUpdatedAt: LocalDateTime? = null,
)
