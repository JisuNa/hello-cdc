package com.example.hellocdc.temporal.workflow

import com.example.hellocdc.constatns.TransactionStatus
import com.example.hellocdc.temporal.activity.FinancialTransactionActivity
import io.temporal.activity.ActivityOptions
import io.temporal.common.RetryOptions
import io.temporal.workflow.Workflow
import org.slf4j.LoggerFactory
import java.time.Duration

class FinancialTransactionWorkflowImpl : FinancialTransactionWorkflow {
    private val logger = LoggerFactory.getLogger(FinancialTransactionWorkflowImpl::class.java)

    private val opts = ActivityOptions.newBuilder()
        .setStartToCloseTimeout(Duration.ofMillis(5))
        .setRetryOptions(RetryOptions.newBuilder().setMaximumAttempts(3).build())
        .build()

    private val activities = Workflow.newActivityStub(FinancialTransactionActivity::class.java, opts)

    override fun processTransaction(req: TransactionRequest): TransactionResult {
        try {
            logger.info("Starting transaction ${req.transactionId}")

            activities.executeTransaction(req)

            logger.info("Finished transaction ${req.transactionId}")

            return TransactionResult(
                transactionId = req.transactionId,
                status = TransactionStatus.COMPLETED,
                message = "거래 성공"
            )
        } catch (e: Exception) {
            logger.error(e.message, e)

            return TransactionResult(
                transactionId = req.transactionId,
                status = TransactionStatus.FAILED,
                message = "거래 실패"
            )
        }
    }
}