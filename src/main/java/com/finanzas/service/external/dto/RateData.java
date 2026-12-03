package com.finanzas.service.external.dto;

import java.math.BigDecimal;
import java.time.Instant;

public record RateData(
        String base,
        String target,
        BigDecimal mid,
        BigDecimal unit,
        Instant timestamp) {
}
