package org.example.wallets.controller;

import jakarta.validation.Valid;
import org.example.wallets.dto.WalletOperationRequest;
import org.example.wallets.model.Wallet;
import org.example.wallets.service.WalletService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1")
public class WalletController {
    private final WalletService walletService;
    public WalletController(WalletService walletService) {
        this.walletService = walletService;
    }

    @PostMapping("/wallet")
    public ResponseEntity<Void> processOperation(@Valid @RequestBody WalletOperationRequest request){
        walletService.processOperation(
                request.getWalletId(),
                request.getOperationType(),
                request.getAmount());
        return ResponseEntity.ok().build();
    }

    @GetMapping("/wallets/{walletsId}")
    public ResponseEntity<BigDecimal> getWallet(@PathVariable("walletsId") UUID walletsId){
        BigDecimal balance = walletService.getBalance(walletsId);
        return ResponseEntity.ok(balance);
    }
}
