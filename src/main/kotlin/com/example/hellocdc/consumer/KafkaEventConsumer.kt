package com.example.hellocdc.consumer

import com.example.hellocdc.service.TemporalWorkflowService
import com.example.hellocdc.temporal.workflow.TransactionRequest
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.kafka.annotation.KafkaListener
import org.springframework.kafka.support.Acknowledgment
import org.springframework.kafka.support.KafkaHeaders
import org.springframework.messaging.handler.annotation.Header
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.nio.ByteBuffer
import java.util.*

@Component
class KafkaEventConsumer(
    private val objectMapper: ObjectMapper,
    private val temporalWorkflowService: TemporalWorkflowService
) {

    private val logger = LoggerFactory.getLogger(KafkaEventConsumer::class.java)

    @KafkaListener(topics = ["\${app.kafka.topics.customers}"])
    fun consumeEvents(
        @Payload message: String,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: String,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        ack: Acknowledgment
    ) {
        logger.info("Consuming topic {}", topic)
        ack.acknowledge()
    }

    @KafkaListener(topics = ["\${app.kafka.topics.accounts}"])
    fun consumeAccountEvents(
        @Payload message: String,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: String,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        ack: Acknowledgment
    ) {
        logger.info("Consuming account topic {}", topic)
        ack.acknowledge()
    }

    @KafkaListener(topics = ["\${app.kafka.topics.transactions}"])
    fun consumeTransactionEvents(
        @Payload message: String,
        @Header(KafkaHeaders.RECEIVED_TOPIC) topic: String,
        @Header(KafkaHeaders.RECEIVED_PARTITION) partition: String,
        @Header(KafkaHeaders.OFFSET) offset: Long,
        ack: Acknowledgment
    ) {
        logger.info("message : $message")

        val value = objectMapper.readValue(message, Transaction::class.java)
        logger.info("converted value $value")

        startWorkflow(value)
        ack.acknowledge()
    }

    private fun startWorkflow(transaction: Transaction) {

        val transactionRequest = TransactionRequest(
            transactionId = transaction.transactionId,
            fromAccountId = transaction.fromAccountId,
            toAccountId = transaction.toAccountId,
            transactionType = transaction.type.toString(),
            description = transaction.description,
            amount = decodeAmount(transaction.amount),
        )

        temporalWorkflowService.startTransactionWorkflow(transactionRequest)
    }

    private fun decodeAmount(encodedAmount: String?): BigDecimal {
        return try {
            if (encodedAmount.isNullOrBlank()) {
                BigDecimal.ZERO
            } else {
                val decodedBytes = Base64.getDecoder().decode(encodedAmount)
                val buffer = ByteBuffer.wrap(decodedBytes)

                return BigDecimal(buffer.long)
            }
        } catch (e: Exception) {
            BigDecimal.ZERO
        }
    }
}
