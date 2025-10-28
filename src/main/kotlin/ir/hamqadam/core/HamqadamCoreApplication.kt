package ir.hamqadam.core

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.autoconfigure.domain.EntityScan
import org.springframework.boot.autoconfigure.kafka.KafkaAutoConfiguration
import org.springframework.boot.runApplication
import org.springframework.cloud.openfeign.EnableFeignClients
import org.springframework.data.jpa.repository.config.EnableJpaRepositories
import org.springframework.scheduling.annotation.EnableAsync

@SpringBootApplication(exclude = [KafkaAutoConfiguration::class])
@EnableJpaRepositories(basePackages = ["ir.hamqadam.core.features.*.repository"])
@EntityScan(basePackages = ["ir.hamqadam.core.features.*.model", "ir.hamqadam.core.share.model"])
@EnableAsync()
@EnableFeignClients
class HamqadamCoreApplication

fun main(args: Array<String>) {
    runApplication<HamqadamCoreApplication>(*args)
}
