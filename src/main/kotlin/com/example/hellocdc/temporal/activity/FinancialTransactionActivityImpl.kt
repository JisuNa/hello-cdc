package com.example.hellocdc.temporal.activity

import com.example.hellocdc.temporal.workflow.TransactionRequest
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component

@Component
class FinancialTransactionActivityImpl : FinancialTransactionActivity {

    private val logger = LoggerFactory.getLogger(FinancialTransactionActivityImpl::class.java)

    override fun executeTransaction(req: TransactionRequest) {
        logger.info("executing transaction ${req.transactionId}")
    }
}