package ir.hamqadam.core.service

// For recipient and actor
import ir.hamqadam.core.model.Post
import ir.hamqadam.core.model.Project
import ir.hamqadam.core.model.Routine
import ir.hamqadam.core.model.Team

interface NotificationService {
    /**
     * Creates and dispatches a notification.
     * "Dispatching" in Phase 1 might mean saving to DB for in-app, logging,
     * and potentially triggering email/Telegram if configured.
     *
     * @param recipientUserId     ID of the user receiving the notification.
     * @param notificationType    A string key identifying the type of notification.
     * @param titleParams         Parameters for constructing the i18n title.
     * @param messageParams       Parameters for constructing the i18n message.
     * @param relatedEntityType   (Optional) Type of entity related to this notification.
     * @param relatedEntityId     (Optional) ID of the related entity.
     * @param actionUrl           (Optional) URL for a call to action.
     * @param actorUserId         (Optional) ID of the user who initiated the action.
     */
    fun sendNotification(
        recipientUserId: kotlin.String?,
        notificationType: kotlin.String?,
        titleParams: kotlin.collections.MutableMap<kotlin.String?, kotlin.Any?>?,
        messageParams: kotlin.collections.MutableMap<kotlin.String?, kotlin.Any?>?,
        relatedEntityType: kotlin.String?,
        relatedEntityId: kotlin.String?,
        actionUrl: kotlin.String?,
        actorUserId: kotlin.String?,
    )

    // --- Specific notification methods (examples) ---
    fun notifyTeamInvitation(
        invitedUser: ir.hamqadam.core.model.User?,
        team: Team?,
        invitingUser: ir.hamqadam.core.model.User?,
    )

    fun notifyTeamInvitationResponse(
        invitingUser: ir.hamqadam.core.model.User?,
        team: Team?,
        respondingUser: ir.hamqadam.core.model.User?,
        accepted: Boolean,
    )

    fun notifyTeamJoinRequest(
        teamAdmins: kotlin.collections.MutableList<ir.hamqadam.core.model.User?>?,
        team: Team?,
        requestingUser: ir.hamqadam.core.model.User?,
    )

    fun notifyTeamJoinRequestResponse(
        requestingUser: ir.hamqadam.core.model.User?,
        team: Team?,
        approved: Boolean,
    )

    fun notifyNewPostInTeam(
        teamMembersToNotify: kotlin.collections.MutableList<ir.hamqadam.core.model.User?>?,
        post: Post?,
        team: Team?,
    )

    fun notifyNewCommentOnPost(
        postAuthor: ir.hamqadam.core.model.User?,
        comment: ir.hamqadam.core.model.Comment?,
        post: Post?,
        commenter: ir.hamqadam.core.model.User?,
    )

    fun notifyCommentReply(
        parentCommentAuthor: ir.hamqadam.core.model.User?,
        reply: ir.hamqadam.core.model.Comment?,
        parentComment: ir.hamqadam.core.model.Comment?,
        replier: ir.hamqadam.core.model.User?,
    )

    fun notifyUserMentionedInPost(
        mentionedUser: ir.hamqadam.core.model.User?,
        post: Post?,
        mentioningUser: ir.hamqadam.core.model.User?,
    )

    fun notifyUserMentionedInComment(
        mentionedUser: ir.hamqadam.core.model.User?,
        comment: ir.hamqadam.core.model.Comment?,
        mentioningUser: ir.hamqadam.core.model.User?,
    )

    fun notifyTaskAssigned(
        assignee: ir.hamqadam.core.model.User?, // Task task,
        project: Project?,
        assigner: ir.hamqadam.core.model.User?,
    )

    fun notifyRoutineReminder(
        participant: ir.hamqadam.core.model.User?,
        routine: Routine?,
    )

    /**
     * Retrieves notifications for a specific user.
     *
     * @param userId   The ID of the user.
     * @param pageable Pagination information.
     * @return A Page of Notifications.
     */
    fun getUserNotifications(
        userId: kotlin.String?,
        pageable: org.springframework.data.domain.Pageable?,
    ): org.springframework.data.domain.Page<ir.hamqadam.core.model.Notification?>?

    /**
     * Marks a specific notification as read.
     *
     * @param notificationId The ID of the notification.
     * @param userId         The ID of the user who owns the notification (for security).
     * @return True if marked as read, false otherwise.
     * @throws ir.hamqadam.core.exception.ResourceNotFoundException if notification not found.
     * @throws ir.hamqadam.core.exception.UnauthorizedException if user does not own notification.
     */
    fun markNotificationAsRead(
        notificationId: kotlin.String?,
        userId: kotlin.String?,
    ): Boolean

    /**
     * Marks multiple notifications as read for a user.
     * @param notificationIds List of notification IDs.
     * @param userId The ID of the user.
     * @return Number of notifications marked as read.
     */
    fun markMultipleNotificationsAsRead(
        notificationIds: kotlin.collections.MutableList<kotlin.String?>?,
        userId: kotlin.String?,
    ): Long

    /**
     * Marks all unread notifications for a user as read.
     *
     * @param userId The ID of the user.
     * @return The number of notifications marked as read.
     */
    fun markAllNotificationsAsRead(userId: kotlin.String?): Long

    /**
     * Gets the count of unread notifications for a user.
     * @param userId The ID of the user.
     * @return Count of unread notifications.
     */
    fun getUnreadNotificationCount(userId: kotlin.String?): Long
}
