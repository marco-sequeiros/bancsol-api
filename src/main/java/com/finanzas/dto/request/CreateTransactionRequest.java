package com.finanzas.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransactionRequest {

    @NotNull
    @DecimalMin("0.01")
    @Digits(integer = 17, fraction = 2)
    @Schema(example = "5000.00", description = "Monto depositado")
    private BigDecimal amount;

    @NotBlank
    @Size(max = 500)
    @Schema(example = "Sueldo de diciembre")
    private String description;

    @NotNull
    @Schema(example = "2025-12-01", description = "Fecha de la transacción")
    private LocalDate dateTransaction;

    @NotBlank
    @Size(max = 150)
    @Schema(example = "Pago de quicena")
    private String source;

    @NotBlank
    @Schema(example = "BOB", allowableValues = {"BOB", "USD"})
    private String currency;
}
