package com.finanzas.service.external.dto;

import com.fasterxml.jackson.annotation.JsonProperty;

public record RateEnvelope(
        @JsonProperty("status_code")
        int statusCode,
        RateData data) {
}
