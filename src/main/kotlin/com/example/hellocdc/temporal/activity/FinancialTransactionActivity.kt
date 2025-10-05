package com.example.hellocdc.temporal.activity

import com.example.hellocdc.temporal.workflow.TransactionRequest
import io.temporal.activity.ActivityInterface
import io.temporal.activity.ActivityMethod

@ActivityInterface
interface FinancialTransactionActivity {

    @ActivityMethod
    fun executeTransaction(req: TransactionRequest)
}
