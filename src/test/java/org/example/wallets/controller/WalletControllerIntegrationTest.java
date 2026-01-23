package org.example.wallets.controller;

import org.example.wallets.dto.WalletOperationRequest;
import org.example.wallets.model.OperationType;
import org.example.wallets.model.Wallet;
import org.example.wallets.repository.WalletRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
@Transactional
public class WalletControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private WalletRepository walletRepository;

    private UUID walletId;
    private Wallet wallet;

    @BeforeEach
    void setUp() {
        walletId = UUID.randomUUID();
        Wallet wallet = new Wallet();
        wallet.setId(walletId);
        wallet.setBalance(new BigDecimal("1000.00"));
        wallet.setVersion(0);
        walletRepository.save(wallet);
    }

    @Test
    void testDepositOperation() throws Exception {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId,
                OperationType.DEPOSIT,
                new BigDecimal("500.00")
        );

        String jsonRequest = """
            {
                "walletId": "%s",
                "operationType": "DEPOSIT",
                "amount": 500.00
            }
            """.formatted(walletId);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isOk())
                .andExpect(content().string("1500.00"));
    }

    @Test
    void testWithdrawOperation() throws Exception {
        WalletOperationRequest request = new WalletOperationRequest(
                walletId,
                OperationType.WITHDRAWAL,
                new BigDecimal("300.00")
        );

        String jsonRequest = """
            {
                "walletId": "%s",
                "operationType": "WITHDRAWAL",
                "amount": 300.00
            }
            """.formatted(walletId);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isOk());

        mockMvc.perform(get("/api/v1/wallets/{walletId}", walletId))
                .andExpect(status().isOk())
                .andExpect(content().string("700.00"));
    }

    @Test
    void testInsufficientFunds() throws Exception {
        String jsonRequest = """
            {
                "walletId": "%s",
                "operationType": "WITHDRAWAL",
                "amount": 1500.00
            }
            """.formatted(walletId);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").value(containsString("Insufficient funds")));
    }

    @Test
    void testWalletNotFound() throws Exception {
        UUID nonExistentId = UUID.randomUUID();

        String jsonRequest = """
            {
                "walletId": "%s",
                "operationType": "DEPOSIT",
                "amount": 100.00
            }
            """.formatted(nonExistentId);

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(jsonRequest))
                .andExpect(status().isNotFound());
    }

    @Test
    void testInvalidJson() throws Exception {
        String invalidJson = """
            {
                "walletId": "invalid-uuid",
                "operationType": "DEPOSIT",
                "amount": "not-a-number"
            }
            """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    void testValidationErrors() throws Exception {
        String invalidRequest = """
            {
                "walletId": null,
                "operationType": "DEPOSIT",
                "amount": -100.00
            }
            """;

        mockMvc.perform(post("/api/v1/wallet")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(invalidRequest))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").exists());
    }
}
