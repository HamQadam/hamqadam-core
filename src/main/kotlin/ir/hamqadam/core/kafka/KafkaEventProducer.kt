package ir.hamqadam.core.kafka

import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.kafka.core.KafkaTemplate
import org.springframework.stereotype.Service

/*
very basic kafka emitter
 */
@ConditionalOnProperty(value = arrayOf("hamqadam.kafka.enable"), havingValue = "true")
@Service
class KafkaEventProducer(
    @Value("\${hamqadam.kafka.showcase.topic}")
    private val kafkaTopic: String,
    private val kafkaTemplates: KafkaTemplate<String, Showcase>,
) {
    fun send(event: Showcase) {
        kafkaTemplates.send(kafkaTopic, event)
    }
}
