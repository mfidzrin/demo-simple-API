package com.example.demo.service.impl;

import com.example.demo.adapter.CurrencyAdapter;
import com.example.demo.model.CurrencyInfo;
import com.example.demo.model.CurrencyPageResponse;
import com.example.demo.service.CurrencyService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class CurrencyServiceImpl implements CurrencyService {

    private final CurrencyAdapter currencyAdapter;

    @Override
    public Mono<CurrencyPageResponse> getCurrencies(int page, int size) {
        log.info("Business: Retrieving currencies - page: {}, size: {}", page, size);
        
        return currencyAdapter.getAllCurrencies()
                .map(currencies -> {
                    int totalElements = currencies.size();
                    int totalPages = (int) Math.ceil((double) totalElements / size);
                    int startIndex = page * size;
                    int endIndex = Math.min(startIndex + size, totalElements);
                    
                    List<CurrencyInfo> pageContent = currencies.subList(startIndex, endIndex);
                    
                    CurrencyPageResponse response = new CurrencyPageResponse();
                    response.setContent(pageContent);
                    response.setPage(page);
                    response.setSize(size);
                    response.setTotalElements(totalElements);
                    response.setTotalPages(totalPages);
                    
                    log.info("Business: Returning {} currencies for page {} of {}", 
                            pageContent.size(), page, totalPages);
                    return response;
                });
    }
}