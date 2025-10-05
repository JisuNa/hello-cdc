package com.example.hellocdc

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication
import org.springframework.kafka.annotation.EnableKafka

@EnableKafka
@SpringBootApplication
class HelloCdcApplication

fun main(args: Array<String>) {
    runApplication<HelloCdcApplication>(*args)
}
