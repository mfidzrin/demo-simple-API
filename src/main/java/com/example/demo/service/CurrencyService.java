package com.example.demo.service;

import com.example.demo.model.CurrencyPageResponse;
import reactor.core.publisher.Mono;

public interface CurrencyService {
    
    Mono<CurrencyPageResponse> getCurrencies(int page, int size);
}