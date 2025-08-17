package ir.hamqadam.core.model.converter

import jakarta.persistence.AttributeConverter
import jakarta.persistence.Converter

/**
 * Converts a List of Strings into a single comma-separated String for database storage,
 * and converts it back to a List when reading from the database. This allows storing
 * simple collections in a single database column.
 */
@Converter
class StringListConverter : AttributeConverter<List<String>, String> {

    private val separator = ","

    override fun convertToDatabaseColumn(attribute: List<String>?): String? {
        return attribute?.joinToString(separator)
    }

    override fun convertToEntityAttribute(dbData: String?): List<String>? {
        // Return null if the database data is null, otherwise split into a list.
        return dbData?.split(separator)?.map { it.trim() }
    }
}