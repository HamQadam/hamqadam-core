package ir.hamqadam.core.model

sealed class Commentable {
    abstract val id: String
    abstract val type: String
}
