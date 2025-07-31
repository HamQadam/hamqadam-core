package ir.hamqadam.core.model.communication

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

/**
 * Represents a formal question asked about a specific entity, requiring a structured answer.
 * This is different from a general conversation message. It's designed to capture specific data.
 * For example, asking for a specific date on a Task, or a Yes/No confirmation on an Expense.
 */
@Entity
@Table(name = "questions")
class Question(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),

    /** The question text itself. */
    @Column(nullable = false)
    var text: String,

    /** The expected format of the answer. */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    var answerType: AnswerType,

    // --- ASKER & ASSIGNEE FIX ---
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "asker_id", nullable = false)
    val asker: User,

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "assignee_id", nullable = false)
    val assignee: User,


    /** The actual answer, stored as a string and parsed based on answerType. */
    @Lob
    @Column(columnDefinition = "TEXT")
    var answerValue: String? = null,

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 50)
    var status: QuestionStatus = QuestionStatus.PENDING,

    // --- Polymorphic Relationship ---
    /** The ID of the entity that this question is about. */
    @Column(nullable = false)
    val targetEntityId: UUID,

    /** The type of entity this question is about. Example: "TASK", "EXPENSE", "ACHIEVEMENT". */
    @Column(nullable = false, length = 50)
    val targetEntityType: String,

    @Column(nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),

    var answeredAt: Instant? = null
)

enum class AnswerType { TEXT, BOOLEAN, MULTI_CHOICE, NUMBER, DATE, DATETIME }
enum class QuestionStatus { PENDING, ANSWERED, CANCELED }
