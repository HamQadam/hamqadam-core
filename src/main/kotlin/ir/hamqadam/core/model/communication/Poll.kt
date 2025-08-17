package ir.hamqadam.core.model.communication

import ir.hamqadam.core.model.identity.User
import jakarta.persistence.*
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "polls")
class Poll(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) var question: String,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "creator_id", nullable = false) val creator: User,
    @OneToMany(mappedBy = "poll", cascade = [CascadeType.ALL], orphanRemoval = true) var options: MutableList<PollOption> = mutableListOf(),
    var closesAt: Instant? = null,
    val createdAt: Instant = Instant.now()
)

@Entity
@Table(name = "poll_options")
class PollOption(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),
    @Column(nullable = false) val text: String,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "poll_id", nullable = false) val poll: Poll
)

@Entity
@Table(name = "poll_votes", uniqueConstraints = [UniqueConstraint(columnNames = ["poll_option_id", "user_id"])])
class PollVote(
    @Id @GeneratedValue(strategy = GenerationType.AUTO)
    val id: UUID = UUID.randomUUID(),
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "poll_option_id", nullable = false) val pollOption: PollOption,
    @ManyToOne(fetch = FetchType.LAZY) @JoinColumn(name = "user_id", nullable = false) val user: User,
    val createdAt: Instant = Instant.now()
)