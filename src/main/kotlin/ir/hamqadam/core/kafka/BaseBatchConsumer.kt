package ir.hamqadam.core.kafka

import com.fasterxml.jackson.core.type.TypeReference
import com.fasterxml.jackson.databind.ObjectMapper
import ir.hamqadam.core.exception.KafkaProcessException
import ir.hamqadam.core.utils.CoroutineUtil
import kotlinx.coroutines.delay
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.context.ApplicationListener
import org.springframework.context.event.ContextClosedEvent
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.kafka.support.Acknowledgment

// Async Coroutine processing and DLQ
// Need to process() to add your custom handler.
// To use DLQ, Create a topic with the prefix dlq_* and the consumer class name
// e.g. dlq_PushDeliveryConsumer

abstract class BaseCoroutineConsumer<E : Any>(
    private val typeReference: TypeReference<E>,
) : ApplicationListener<ContextClosedEvent> {
    @Autowired
    protected lateinit var mapper: ObjectMapper

    @Autowired
    protected lateinit var kafkaTemplate: KafkaTemplate<String, E>

    private val logger = LoggerFactory.getLogger(javaClass)

    private var shuttingDown = false

    override fun onApplicationEvent(event: ContextClosedEvent) {
        shuttingDown = true
        logger.warn(" ${event.timestamp} - ${event.source} - ${event.applicationContext.beanDefinitionCount}")
    }

    protected open fun receive(
        records: List<String>,
        ack: Acknowledgment,
    ) {
        if (handle(records)) {
            ack.acknowledge()
        } else {
            throw KafkaProcessException()
        }
    }

    private fun handle(records: List<String>): Boolean {
        if (shuttingDown) {
            return false
        }

        val deserializedRecords: List<E> =
            records.mapNotNull { rec ->
                try {
                    parse(rec)
                } catch (e: Exception) {
                    logger.warn("Kafka job (${javaClass.simpleName}) received bad record: $rec. Error msg: ${e.message}")
                    null
                }
            }

        return if (deserializedRecords.isNotEmpty()) {
            doProcessing(deserializedRecords)
        } else {
            true
        }
    }

    private fun doProcessing(records: List<E>): Boolean {
        CoroutineUtil.processConcurrentlySuspend(records, exceptionHandler) { record ->
            var attempts = 0
            while (attempts < 3) {
                try {
                    process(record)
                    break
                } catch (e: Exception) {
                    attempts++
                    if (attempts >= 3) {
                        logger.error("Failed to process record after 3 attempts: $record", e)
                        sendToDLQ(record)
                    } else {
                        delay(1000)
                    }
                }
            }
        }
        return true
    }

    protected open fun parse(record: String): E = mapper.readValue(record, typeReference)

    // this one is used when running with coroutines
    protected open suspend fun process(record: E): Unit = throw NotImplementedError("Single record processing not implemented")

    // Dead-Letter-Queue Producer
    protected open fun sendToDLQ(record: E) {
        try {
            val dlqTopic = "dlq_${this::class.java.simpleName}"
            kafkaTemplate.send(dlqTopic, record)
        } catch (e: Exception) {
            logger.error("Failed to send record to DLQ: $record", e)
        }
    }

    protected val exceptionHandler =
        kotlinx.coroutines.CoroutineExceptionHandler { _, throwable ->
            logger.error("Unhandled coroutine error: ${throwable.message}", throwable)
        }
}
