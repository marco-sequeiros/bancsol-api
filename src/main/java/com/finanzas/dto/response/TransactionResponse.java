package com.finanzas.dto.response;

import com.finanzas.enums.Currency;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransactionResponse {

    @Schema(example = "42")
    private Long id;

    @Schema(example = "1")
    private Long userId;

    @Schema(example = "5000.00")
    private BigDecimal amount;

    @Schema(example = "Sueldo de mes x")
    private String description;

    @Schema(example = "2025-12-01")
    private LocalDate dateTransaction;

    @Schema(example = "Sueldo")
    private String source;

    @Schema(example = "BOB")
    private Currency currency;
}
