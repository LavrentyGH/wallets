package org.example.wallets.service;

import org.example.wallets.model.OperationType;

import java.math.BigDecimal;
import java.util.UUID;

public interface WalletService {
    void processOperation(UUID walletId, OperationType operationType, BigDecimal amount);
    BigDecimal getBalance(UUID walletId);
}
