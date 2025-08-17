package ir.hamqadam.core.service.communication

import ir.hamqadam.core.dto.communication.PollCreationRequest
import ir.hamqadam.core.exception.BadRequestException
import ir.hamqadam.core.exception.ResourceNotFoundException
import ir.hamqadam.core.model.communication.Poll
import ir.hamqadam.core.model.communication.PollOption
import ir.hamqadam.core.model.communication.PollVote
import ir.hamqadam.core.model.identity.User
import ir.hamqadam.core.repository.communication.PollOptionRepository
import ir.hamqadam.core.repository.communication.PollRepository
import ir.hamqadam.core.repository.communication.PollVoteRepository
import ir.hamqadam.core.service.BaseService
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.*

@Service
@Transactional
class PollService(
    private val repository: PollRepository,
    private val voteRepository: PollVoteRepository,
    private val pollOptionRepository: PollOptionRepository // Assuming this repository exists
) : BaseService<Poll, UUID>(repository, "Poll") {

    /**
     * Creates a new poll with its options.
     */
    fun createPoll(request: PollCreationRequest, creator: User): Poll {
        val poll = Poll(creator = creator, question = request.question, closesAt = null)
        val options = request.options.map { PollOption(text = it, poll = poll) }
        poll.options.addAll(options)
        return super.create(poll)
    }

    /**
     * Casts a vote on a poll option for a user.
     * Prevents a user from voting more than once on the same poll.
     * @throws ResourceNotFoundException if the poll option does not exist.
     * @throws BadRequestException if the user has already voted on this poll.
     */
    fun vote(pollOptionId: UUID, voter: User) {
        val option = pollOptionRepository.findById(pollOptionId)
            .orElseThrow { ResourceNotFoundException("PollOption", "id", pollOptionId) }

        // Check if the user has already voted on any option of this specific poll
        val pollId = option.poll.id
        if (voteRepository.existsByIdAndUserId(pollId, voter.id)) {
            throw BadRequestException("poll.vote.alreadyVoted")
        }

        val vote = PollVote(pollOption = option, user = voter)
        voteRepository.save(vote)
    }
}