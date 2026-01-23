package org.example.wallets.service;


import org.example.wallets.exception.InsufficientFundsException;
import org.example.wallets.exception.WalletNotFoundException;
import org.example.wallets.model.OperationType;
import org.example.wallets.model.Wallet;
import org.example.wallets.repository.WalletRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
public class PessimisticLockWalletService implements WalletService {
    private final WalletRepository walletRepository;

    public PessimisticLockWalletService(WalletRepository walletRepository) {
        this.walletRepository = walletRepository;
    }

    @Override
    @Transactional
    public void processOperation(UUID walletId, OperationType operationType, BigDecimal amount) {
        Wallet wallet = walletRepository.findByIdWithLock(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));

        BigDecimal newBalance;
        if (operationType == OperationType.DEPOSIT) {
            newBalance = wallet.getBalance().add(amount);
        } else {
            if (wallet.getBalance().compareTo(amount) < 0) {
                throw new InsufficientFundsException("Insufficient funds. Current balance: " + wallet.getBalance());
            }
            newBalance = wallet.getBalance().subtract(amount);
        }
        wallet.setBalance(newBalance);
        walletRepository.save(wallet);
    }

    @Override
    public BigDecimal getBalance(UUID walletId) {
        Wallet wallet = walletRepository.findById(walletId)
                .orElseThrow(() -> new WalletNotFoundException(walletId));
        return wallet.getBalance();
    }
}
