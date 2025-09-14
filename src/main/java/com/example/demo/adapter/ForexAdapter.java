package com.example.demo.adapter;

import com.example.demo.model.ForexRatesResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@Slf4j
@Component
@RequiredArgsConstructor
public class ForexAdapter {

    private static final String FRANKFURTER_BASE_URL = "https://api.frankfurter.dev";
    
    private final WebClient webClient;

    public Mono<ForexRatesResponse> getLatestRates(String baseCurrency) {
        log.info("Fetching latest exchange rates for base currency: {}", baseCurrency);
        
        return webClient.get()
                .uri(FRANKFURTER_BASE_URL + "/v1/latest?base={base}", baseCurrency)
                .retrieve()
                .bodyToMono(ForexRatesResponse.class)
                .doOnSuccess(response -> log.info("Successfully fetched rates for {} on {}", 
                        response.getBase(), response.getDate()))
                .doOnError(error -> log.error("Failed to fetch exchange rates for base currency: {}", 
                        baseCurrency, error));
    }

    public Mono<BigDecimal> getExchangeRate(String baseCurrency, String targetCurrency) {
        log.info("Fetching exchange rate from {} to {}", baseCurrency, targetCurrency);
        
        return getLatestRates(baseCurrency)
                .map(response -> response.getRates().get(targetCurrency))
                .doOnNext(rate -> {
                    if (rate != null) {
                        log.info("Exchange rate {} to {}: {}", baseCurrency, targetCurrency, rate);
                    } else {
                        log.warn("Exchange rate not found for {} to {}", baseCurrency, targetCurrency);
                    }
                });
    }
}