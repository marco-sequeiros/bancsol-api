package com.finanzas.service.external;

import com.finanzas.dto.response.ExchangeRateResponse;
import com.finanzas.enums.Currency;
import com.finanzas.service.external.dto.RateEnvelope;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientException;
import org.springframework.web.server.ResponseStatusException;

import java.net.http.HttpTimeoutException;

@Service
public class HexaRateService {
    private final RestClient restClient;

    public HexaRateService(@Qualifier("hexaRateRestClient") RestClient restClient) {
        this.restClient = restClient;
    }

    public ExchangeRateResponse getUsdBobRate() {
        try {
            RateEnvelope response = restClient.get().uri("/api/rates/USD/BOB/latest")
                    .retrieve().body(RateEnvelope.class);
            return new ExchangeRateResponse(Currency.USD, Currency.BOB, response.data().mid(),
                    response.data().timestamp());
        } catch (RestClientException ex) {
            throw new RuntimeException("No fue posible consultar HexaRate", ex);
        }
    }

}
