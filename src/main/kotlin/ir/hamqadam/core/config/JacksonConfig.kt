package ir.hamqadam.core.config

import com.fasterxml.jackson.databind.ObjectMapper
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule
import com.fasterxml.jackson.module.kotlin.KotlinModule
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration

@Configuration
class JacksonConfig {
    @Bean
    fun objectMapper(): ObjectMapper {
        val mapper = ObjectMapper()

        // این ماژول برای کار با تاریخ و زمان جاواست و باید باقی بماند
        mapper.registerModule(JavaTimeModule())

        // این خط برای پشتیبانی از data class های کاتلین اضافه شد
        mapper.registerModule(KotlinModule.Builder().build())

        return mapper    }
}