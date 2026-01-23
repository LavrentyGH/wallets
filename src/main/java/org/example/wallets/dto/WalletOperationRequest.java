package org.example.wallets.dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.*;
import org.example.wallets.model.OperationType;

import java.math.BigDecimal;
import java.util.UUID;

public class WalletOperationRequest {
    @NotNull(message = "walletId is required")
    private UUID walletId;

    @NotNull(message = "operationType is required")
    private OperationType operationType;

    @NotNull(message = "amount is required")
    @Positive(message = "amount must be positive")
    private BigDecimal amount;

    @JsonCreator
    public WalletOperationRequest(
            @JsonProperty("walletId") UUID walletId,
            @JsonProperty("operationType") OperationType operationType,
            @JsonProperty("amount") BigDecimal amount) {
        this.walletId = walletId;
        this.operationType = operationType;
        this.amount = amount;
    }

    public @NotNull(message = "walletId is required") UUID getWalletId() {
        return walletId;
    }

    public @NotNull(message = "operationType is required") OperationType getOperationType() {
        return operationType;
    }

    public @NotNull(message = "amount is required") @Positive(message = "amount must be positive") BigDecimal getAmount() {
        return amount;
    }
}
