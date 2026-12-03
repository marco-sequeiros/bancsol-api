package com.finanzas.dto.response;

import com.finanzas.enums.Currency;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.Instant;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeRateResponse {
    @Schema(example = "USD")
    private Currency base;

    @Schema(example = "BOB")
    private Currency target;

    @Schema(example = "6.92", description = "BOB por 1 USD")
    private BigDecimal rate;

    @Schema(example = "2025-12-01T00:00:00Z")
    private Instant timestamp;
}
