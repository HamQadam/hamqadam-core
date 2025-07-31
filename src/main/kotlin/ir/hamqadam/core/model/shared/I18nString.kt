package ir.hamqadam.core.model.shared

import jakarta.persistence.Embeddable
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.io.Serializable

/**
 * Represents a multi-language string, designed to be embedded in other entities.
 *
 * This class is mapped to a single PostgreSQL `jsonb` column, which is an efficient
 * way to store semi-structured data like internationalized text.
 * The `@JdbcTypeCode(SqlTypes.JSON)` annotation tells Hibernate to use its JSON type mapping.
 *
 * It must implement `Serializable` as it is part of an entity's identity.
 */
@Embeddable
data class I18nString(
    var en: String?,
    var fa: String?,
    var ar: String?
) : Serializable