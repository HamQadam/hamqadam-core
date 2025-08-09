package ir.hamqadam.core.kafka

import com.fasterxml.jackson.core.type.TypeReference
import org.slf4j.LoggerFactory
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.stereotype.Component

// we should inherit this
sealed class Event(
    val type: String,
)

//  sth like
data class Showcase(
    val userId: String,
) : Event("user.interaction")

@ConditionalOnProperty(value = ["hamqadam.kafka.enable"], havingValue = "true")
@Component
class KafkaConsumerShowcase : BaseCoroutineConsumer<Showcase>(object : TypeReference<Showcase>() {}) {
    private val logger = LoggerFactory.getLogger(this::class.java)

    @KafkaListener(
        topics = ["\${hamqadam.kafka.showcase.topic}"],
        groupId = "\${hamqadam.kafka.showcase.groupId}",
        concurrency = "\${hamqadam.kafka.showcase.concurrency}",
        properties = [
            "max.poll.records=\${hamqadam.kafka.showcase.max-poll-records}",
        ],
        batch = "true",
    )
    override fun receive(
        records: List<String>,
        ack: Acknowledgment,
    ) {
        super.receive(records, ack)
    }

    override suspend fun process(record: Showcase) {
        // The function that you wanna run
        super.process(record)
    }
}
