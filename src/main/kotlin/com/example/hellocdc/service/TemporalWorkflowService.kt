package com.example.hellocdc.service

import com.example.hellocdc.config.TemporalConfig
import com.example.hellocdc.temporal.activity.FinancialTransactionActivityImpl
import com.example.hellocdc.temporal.workflow.FinancialTransactionWorkflow
import com.example.hellocdc.temporal.workflow.FinancialTransactionWorkflowImpl
import com.example.hellocdc.temporal.workflow.TransactionRequest
import io.temporal.client.WorkflowClient
import io.temporal.client.WorkflowOptions
import io.temporal.worker.Worker
import io.temporal.worker.WorkerFactory
import jakarta.annotation.PostConstruct
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import java.time.Duration

@Service
class TemporalWorkflowService(
    private val workflowClient: WorkflowClient,
    private val workFactory: WorkerFactory,
    private val financialWorker: Worker,
    private val financialTransactionActivity: FinancialTransactionActivityImpl,
    private val financialTransactionActivityImpl: FinancialTransactionActivityImpl
) {

    private val logger = LoggerFactory.getLogger(TemporalWorkflowService::class.java)

    @PostConstruct
    fun registerWorkflowAndActivities() {
        financialWorker.registerWorkflowImplementationTypes(FinancialTransactionActivityImpl::class.java)
        financialWorker.registerActivitiesImplementations(financialTransactionActivityImpl)

        runCatching {
            workFactory.start()
            logger.info("Started workflow worker")
        }.onFailure { ex ->
            logger.error("Failed to start workflow worker", ex)
        }
    }

    fun startTransactionWorkflow(req: TransactionRequest): String {
        val opts = WorkflowOptions.newBuilder()
            .setTaskQueue(TemporalConfig.FINANCIAL_TASK_QUEUE)
            .setWorkflowId("transaction-${req.transactionId}")
            .setWorkflowExecutionTimeout(Duration.ofMinutes(10))
            .build()

        val workflow = workflowClient.newWorkflowStub(FinancialTransactionWorkflow::class.java, opts)

        WorkflowClient.start(workflow::processTransaction, req)

        logger.info("Started workflow transaction-${req.transactionId}")

        return "success"
    }
}
