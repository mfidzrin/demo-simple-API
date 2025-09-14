package com.example.demo.adapter;

import com.example.demo.model.CurrencyInfo;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Component
@RequiredArgsConstructor
public class CurrencyAdapter {

    private static final String CURRENCY_API_URL = "https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@latest/v1/currencies.json";

    private final WebClient webClient;
    private final ObjectMapper objectMapper;

    @Cacheable(value = "currencies", unless = "#result == null")
    public Mono<List<CurrencyInfo>> getAllCurrencies() {
        log.info("Business: Fetching currency list from third-party API");

        return webClient.get()
                .uri(CURRENCY_API_URL)
                .retrieve()
                .bodyToMono(String.class)
                .map(this::parseToMap)
                .map(this::convertToList)
                .doOnSuccess(currencies -> log.info("Business: Retrieved {} currencies from API", currencies.size()))
                .doOnError(error -> log.error("Business: Failed to fetch currencies from third-party API", error));
    }

    private Map<String, String> parseToMap(String jsonResponse) {
        try {
            return objectMapper.readValue(jsonResponse, new TypeReference<>() {
            });
        } catch (Exception e) {
            log.error("Failed to parse currency JSON response", e);
            throw new RuntimeException("Failed to parse currency data", e);
        }
    }

    private List<CurrencyInfo> convertToList(Map<String, String> currencyMap) {
        return currencyMap.entrySet().stream()
                .filter(entry -> StringUtils.isNotBlank(entry.getKey()))
                .map(entry -> {
                    boolean isSupported = entry.getKey().length() <= 3;
                    return new CurrencyInfo().toBuilder().isSupported(isSupported).code(entry.getKey().toUpperCase()).name(entry.getValue()).build();
                })
                .sorted((c1, c2) -> c1.getCode().compareToIgnoreCase(c2.getCode()))
                .collect(Collectors.toList());
    }
}