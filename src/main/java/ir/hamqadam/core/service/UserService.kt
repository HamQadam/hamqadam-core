package ir.hamqadam.core.service

import ir.hamqadam.core.model.User
import ir.hamqadam.core.model.User.*
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.*

// Assuming AccountStatus is an inner enum or separate
// Spring Security's UserDetailsService
interface UserService {
    // Extending UserDetailsService for Spring Security
    /**
     * Registers a new user with email and password.
     *
     * @param fullName i18n map of full name
     * @param email    User's email
     * @param password Raw password
     * @return The created User object
     * @throws ir.hamqadam.core.exception.ValidationException if email already exists or data is invalid
     */
    fun registerNewUserByEmail(fullName: MutableMap<String?, String?>?, email: String?, password: String?): User?

    /**
     * Registers or logs in a user via Telegram.
     * If user exists, updates last login. If not, creates a new user.
     *
     * @param telegramId       Telegram User ID
     * @param telegramUsername Telegram Username (can be null)
     * @param fullNameFromTelegram i18n map of full name obtained from Telegram
     * @return The created or fetched User object
     */
    fun registerOrLoginTelegramUser(
        telegramId: String?,
        telegramUsername: String?,
        fullNameFromTelegram: MutableMap<String?, String?>?
    ): User?

    /**
     * Finds a user by their ID.
     *
     * @param userId The ID of the user.
     * @return An Optional containing the user if found.
     */
    fun findUserById(userId: String?): Optional<User?>?

    /**
     * Finds a user by their email.
     *
     * @param email The email of the user.
     * @return An Optional containing the user if found.
     */
    fun findUserByEmail(email: String?): Optional<User?>?

    /**
     * Finds a user by their email or telegramId.
     *
     * @param emailOrTelegramId The email or telegram id of the user.
     * @return An Optional containing the user if found.
     */
    fun findUserByEmailOrTelegramId(emailOrTelegramId: String?): Optional<User?>?

    /**
     * Finds a user by their Telegram ID.
     *
     * @param telegramId The Telegram ID of the user.
     * @return An Optional containing the user if found.
     */
    fun findUserByTelegramId(telegramId: String?): Optional<User?>?

    /**
     * Updates a user's profile information.
     *
     * @param userId            The ID of the user to update.
     * @param updatedUserFields A User object or DTO containing only the fields to be updated.
     * For this example, let's assume it's a map or a specific DTO.
     * For simplicity, we can pass individual updatable fields.
     * @return The updated User object.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if user not found.
     */
    fun updateUserProfile(
        userId: String?,
        fullName: MutableMap<String?, String?>?,  // i18n
        bio: MutableMap<String?, String?>?,  // i18n
        profilePictures: MutableList<ProfilePicture?>?,  // Assuming ProfilePicture structure
        skills: MutableList<String?>?,  // ... other updatable fields like resumeDetailsText, resumeFileUrl etc.
        publicContactDetails: MutableMap<String?, String?>?,
        linkedSocialProfiles: MutableList<SocialProfileLink?>?
    ): User?

    /**
     * Updates user's notification preferences.
     * @param userId User ID
     * @param notificationPreferences Map representing preferences
     * @return Updated User
     */
    fun updateNotificationPreferences(userId: String?, notificationPreferences: MutableMap<String?, Any?>?): User?

    /**
     * Updates user's privacy settings.
     * @param userId User ID
     * @param privacySettings Map representing settings
     * @return Updated User
     */
    fun updatePrivacySettings(userId: String?, privacySettings: MutableMap<String?, Any?>?): User?

    /**
     * Changes a user's password.
     * @param userId User ID
     * @param oldPassword Current raw password
     * @param newPassword New raw password
     * @return boolean indicating success
     * @throws ir.hamqadam.core.exception.ValidationException if old password doesn't match or new password invalid
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if user not found
     */
    fun changePassword(userId: String?, oldPassword: String?, newPassword: String?): Boolean

    /**
     * Verifies a user's email using a verification token.
     * @param token The verification token.
     * @return boolean indicating success.
     * @throws ir.hamqadam.core.exception.ValidationException if token is invalid or expired.
     */
    // boolean verifyEmail(String token); // Logic for token generation/storage needed
    /**
     * (Admin) Updates a user's account status.
     * @param userId The ID of the user.
     * @param newStatus The new account status.
     * @return The updated User object.
     */
    fun updateUserAccountStatus(userId: String?, newStatus: AccountStatus?): User?

    /**
     * (Admin) Finds all users with pagination.
     * @param pageable Pagination information.
     * @return A Page of Users.
     */
    fun findAllUsers(pageable: Pageable?): Page<User?>?

    /**
     * Searches for users based on a query string (e.g., name, email, skill).
     * For Phase 1, this might be a simple query.
     * @param query The search query.
     * @param pageable Pagination information.
     * @return A Page of matching Users.
     */
    fun searchUsers(query: String?, pageable: Pageable?): Page<User?>?
}