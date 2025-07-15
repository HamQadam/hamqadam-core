package ir.hamqadam.core.service

// Using the DTO for updates
import ir.hamqadam.core.controller.dto.admin.SystemSettingDTO
import ir.hamqadam.core.model.SystemSetting
import java.util.*

interface SystemSettingsService {
    /**
     * Retrieves a specific system setting by its key.
     *
     * @param key The key of the setting.
     * @return An Optional containing the SystemSetting if found.
     */
    fun getSetting(key: String?): Optional<SystemSetting?>?

    /**
     * Retrieves the string value of a setting, with a default if not found.
     * @param key The key of the setting.
     * @param defaultValue The value to return if the setting is not found.
     * @return The setting value or the default.
     */
    fun getString(key: String?, defaultValue: String?): String?

    /**
     * Retrieves the integer value of a setting, with a default if not found or not an integer.
     * @param key The key of the setting.
     * @param defaultValue The value to return if the setting is not found or invalid.
     * @return The setting value or the default.
     */
    fun getInt(key: String?, defaultValue: Int): Int

    /**
     * Retrieves the boolean value of a setting, with a default if not found.
     * Recognizes "true", "yes", "1" as true (case-insensitive).
     * @param key The key of the setting.
     * @param defaultValue The value to return if the setting is not found.
     * @return The setting value or the default.
     */
    fun getBoolean(key: String?, defaultValue: Boolean): Boolean

    /**
     * Retrieves all system settings.
     *
     * @return A list of all SystemSettings.
     */
    val allSettings: MutableList<SystemSetting>?

    /**
     * Creates or updates a single system setting.
     *
     * @param key         The key of the setting.
     * @param value       The new value for the setting.
     * @param description (Optional) i18n description for the setting.
     * @param typeHint    (Optional) type hint for the value.
     * @return The created or updated SystemSetting.
     */
    fun saveSetting(
        key: String?,
        value: String?,
        description: MutableMap<String?, String?>?,
        typeHint: String?
    ): SystemSetting?

    /**
     * Updates a list of system settings.
     * This typically comes from the AdminController.
     * @param settingsToUpdate List of SystemSettingDTOs.
     * @return List of updated SystemSetting objects.
     */
    fun updateSettings(settingsToUpdate: MutableList<SystemSettingDTO?>?): MutableList<SystemSetting?>?


    /**
     * Initializes default system settings if they don't already exist.
     * This could be called on application startup.
     */
    fun initializeDefaultSettings()
}