package ir.hamqadam.core.model.shared

/**
 * An enum to represent the type of an author, which can be a User or a Team.
 * Used for polymorphic relationships where content can be created by different entity types.
 */
enum class AuthorType {
    USER,
    TEAM,
}

/**
 * An enum for defining scopes for assignments, budgets, etc.
 * Provides a standardized way to reference different high-level contexts.
 */
enum class AssignmentScope {
    SYSTEM,
    TEAM,
    PROJECT,
}
