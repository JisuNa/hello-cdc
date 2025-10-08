package com.example.hellocdc.constatns

import com.fasterxml.jackson.annotation.JsonProperty

enum class TransactionStatus {
    PENDING, VALIDATING, PROCESSING, COMPLETED, FAILED
}

enum class TransactionType {
    @JsonProperty("DEPOSIT")
    DEPOSIT,
    @JsonProperty("WITHDRAWAL")
    WITHDRAWAL,
    @JsonProperty("TRANSFER")
    TRANSFER
}
