package com.example.demo.controller;

import com.example.demo.api.CurrenciesApi;
import com.example.demo.model.CurrencyPageResponse;
import com.example.demo.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CurrenciesController implements CurrenciesApi {

    private final CurrencyService currencyService;

    @Override
    public Mono<ResponseEntity<CurrencyPageResponse>> getCurrencies(Integer page, Integer size, ServerWebExchange exchange) {
        log.info("Retrieving currencies for page: {}", page);

        return currencyService.getCurrencies(page, size)
                .map(ResponseEntity::ok)
                .doOnSuccess(response -> log.info("Retrieved currencies page {} with {} items",
                        page, response.getBody().getContent().size()))
                .doOnError(error -> log.error("Failed to retrieve currencies for page: {}", page, error));
    }

}