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
public class BalanceResponse {
    @Schema(example = "1")
    private Long userId;

    @Schema(example = "2025-12-01")
    private LocalDate startDate;

    @Schema(example = "2025-12-31")
    private LocalDate endDate;

    @Schema(example = "BOB")
    private Currency currency;

    @Schema(example = "5692.00")
    private BigDecimal total;

    @Schema(example = "3")
    private int transactionCount;

    @Schema(description = "Tipo de cambio")
    private ExchangeRateResponse exchangeRate;
}
