package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.communication.PollCreationRequest
import ir.hamqadam.core.model.communication.Poll
import ir.hamqadam.core.model.communication.PollOption
import ir.hamqadam.core.model.communication.PollVote
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.PollRepository
import ir.hamqadam.core.service.BaseService
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class PollService(
    repository: PollRepository,
    private val voteRepository: PollVoteRepository
) : BaseService<Poll, UUID>(repository, "Poll") {

    fun createPoll(request: PollCreationRequest, creator: User): Poll {
        val poll = Poll(creator = creator, question = request.question)
        val options = request.options.map { PollOption(text = it, poll = poll) }
        poll.options.addAll(options)
        return super.create(poll)
    }

    fun vote(pollOptionId: UUID, voter: User) {
        // Logic to ensure user has not voted before and option belongs to poll
        val vote = PollVote(
            pollOption = PollOption(
                id = pollOptionId,
                text = "",
                poll = Poll(id = UUID.randomUUID(), question = "", creator = voter)
            ), user = voter
        )
        voteRepository.save(vote)
    }
}