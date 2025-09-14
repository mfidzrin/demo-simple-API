package com.example.demo.model;

import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Map;

@Data
public class ForexRatesResponse {
    
    @JsonProperty("base")
    private String base;
    
    @JsonProperty("date")
    private LocalDate date;
    
    @JsonProperty("rates")
    private Map<String, BigDecimal> rates;
}