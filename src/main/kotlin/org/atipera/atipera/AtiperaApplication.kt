package org.atipera.atipera

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.context.annotation.PropertySource

@SpringBootApplication
@PropertySource("classpath:application.properties")
class AtiperaApplication

fun main(args: Array<String>) {
    runApplication<AtiperaApplication>(*args)
}
