package com.finanzas.controller;

import com.finanzas.dto.request.CreateTransactionRequest;
import com.finanzas.dto.request.CreateUserRequest;
import com.finanzas.dto.response.*;
import com.finanzas.service.FinanzasService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Positive;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

@CrossOrigin(origins = "*")
@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
@Tag(name = "Finanzas", description = "Ingresos personales y balance consolidado en BOB o USD")

public class FinanzasController {
    private final FinanzasService finanzasService;

    @PostMapping("/users")
    @Operation(summary = "Crear un usuario", description = "Registra un usuario para asociar sus transacciones financieras.")
    @ApiResponse(responseCode = "201", description = "Usuario creado",
            content = @Content(schema = @Schema(implementation = UserResponse.class)))
    public ResponseEntity<UserResponse> createUser(@Valid @RequestBody CreateUserRequest request) {
        return ResponseEntity.status(201).body(finanzasService.createUser(request));
    }

    @PostMapping("/users/{userId}/transactions")
    @Operation(summary = "Registrar una transacción", description = "Registra una transacción y su detalle.")
    @ApiResponse(responseCode = "201", description = "Transacción creada",
            content = @Content(schema = @Schema(implementation = TransactionResponse.class)))
    public ResponseEntity<TransactionResponse> createTransaction(
            @Parameter(example = "1") @PathVariable @Positive Long userId,
            @Valid @RequestBody CreateTransactionRequest request) {
        TransactionResponse response = finanzasService.createTransaction(userId, request);
        return ResponseEntity.created(URI.create("/api/users/" + userId + "/transactions/" + response.getId())).body(response);
    }

    @GetMapping("/users/{userId}/transactions")
    @Operation(summary = "Consultar el historal completo", description = "Reporte consolidado de transaciones.")
    public List<TransactionResponse> getTransactions(@Parameter(example = "1") @PathVariable @Positive Long userId) {
        return finanzasService.getTransactions(userId);
    }

    @GetMapping("/users/{userId}/transactions/{transactionId}")
    @Operation(summary = "Consultar una transacción especifica del usuario")
    public TransactionResponse getTransaction(@Parameter(example = "1") @PathVariable @Positive Long userId,
                                              @Parameter(example = "42") @PathVariable @Positive Long transactionId) {
        return finanzasService.getTransaction(userId, transactionId);
    }

    @GetMapping("/exchange-rate")
    @Operation(summary = "Consultar el cambio actual USD/BOB", description = "Consulta API HexaRate tipos de cambio.")
    public ExchangeRateResponse getExchangeRate() {
        return finanzasService.getExchangeRate();
    }

    @GetMapping("/users/{userId}/balance")
    @Operation(summary = "Obtener balance consolidado", description = "Reporte banlance por rangos de fechas y tipo de moneda.")
    public BalanceResponse getBalance(
            @Parameter(example = "1") @PathVariable @Positive Long userId,
            @Parameter(example = "2025-12-01") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(example = "2025-12-31") @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(example = "BOB", schema = @Schema(allowableValues = {"BOB", "USD"})) @RequestParam String currency) {
        return finanzasService.getBalance(userId, startDate, endDate, currency);
    }
}
