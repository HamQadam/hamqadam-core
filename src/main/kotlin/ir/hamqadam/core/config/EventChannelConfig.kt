package ir.hamqadam.core.config

import ir.hamqadam.core.kafka.Event
import kotlinx.coroutines.channels.Channel
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

// Simple global channel config
@Configuration
class EventChannelConfig {
    @Bean
    fun globalChannel(): Channel<Event> = Channel(Channel.UNLIMITED) // TODO(Add limit for the channel )
}
