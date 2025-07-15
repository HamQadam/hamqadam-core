package ir.hamqadam.core.model

// idk if we need this
// it was noted in the comment service
// there might be more than just "Post"
sealed class Commentable {
    abstract val id: String
    abstract val type: String
}
