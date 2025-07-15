package ir.hamqadam.core.repository

import ir.hamqadam.core.model.Comment
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.data.mongodb.repository.Query
import org.springframework.data.mongodb.repository.Update
import org.springframework.stereotype.Repository

@Repository
interface CommentRepository : MongoRepository<Comment, String> {
    /**
     * Finds all comments for a specific target entity, ordered by creation date.
     *
     * @param targetEntityType The type of the entity (e.g., "Post").
     * @param targetEntityId   The ID of the entity.
     * @param pageable         Pagination and sorting information (e.g., sort by createdAt).
     * @return A page of comments for the specified entity.
     */
    fun findByTargetEntityTypeAndTargetEntityId(
        targetEntityType: String,
        targetEntityId: String,
        pageable: Pageable,
    ): Page<Comment>

    /**
     * Finds all comments for a specific target entity and status, ordered by creation date.
     *
     * @param targetEntityType The type of the entity (e.g., "Post").
     * @param targetEntityId   The ID of the entity.
     * @param status           The status of the comment.
     * @param pageable         Pagination and sorting information (e.g., sort by createdAt).
     * @return A page of comments for the specified entity and status.
     */
    fun findByTargetEntityTypeAndTargetEntityIdAndStatus(
        targetEntityType: String,
        targetEntityId: String,
        status: Comment.CommentStatus,
        pageable: Pageable,
    ): Page<Comment>

    /**
     * Finds all replies to a specific parent comment.
     *
     * @param parentCommentId The ID of the parent comment.
     * @param status           The status of the comment.
     * @param pageable        Pagination and sorting information.
     * @return A page of replies.
     */
    fun findByParentCommentIdAndStatus(
        parentCommentId: String,
        status: Comment.CommentStatus,
        pageable: Pageable,
    ): Page<Comment>

    /**
     * Finds comments by a specific author.
     *
     * @param authorUserId The ID of the author.
     * @param status           The status of the comment.
     * @param pageable     Pagination information.
     * @return A page of comments made by the specified author.
     */
    fun findByAuthorUserIdAndStatus(
        authorUserId: String,
        status: Comment.CommentStatus,
        pageable: Pageable,
    ): Page<Comment>

    /**
     * Counts comments for a specific target entity and status.
     * @param targetEntityType The type of the entity.
     * @param targetEntityId The ID of the entity.
     * @param status The status of the comment.
     * @return The number of comments.
     */

    fun countByTargetEntityTypeAndTargetEntityIdAndStatus(
        targetEntityType: String,
        targetEntityId: String,
        status: Comment.CommentStatus,
    ): Long

    /**
     * Updates the thread ID of a comment.
     *
     * @param commentId The ID of the comment to update.
     * @return The number of documents modified.
     */
    @Query("{ '_id' : ?0 }")
    @Update("{ '\$set' : { 'thread_id' : ?0 } }")
    fun updateThreadId(commentId: String): Long
}
