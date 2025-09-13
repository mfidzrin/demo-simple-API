package com.example.demo.controller;

import com.example.demo.api.CollectionsApi;
import com.example.demo.model.Collection;
import com.example.demo.model.CreateCollectionRequest;
import com.example.demo.model.UpdateCollectionRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Slf4j
@RestController
@RequiredArgsConstructor
public class CollectionsController implements CollectionsApi {

    @Override
    public Mono<ResponseEntity<Collection>> createCollection(Mono<CreateCollectionRequest> createCollectionRequest, ServerWebExchange exchange) {
        return CollectionsApi.super.createCollection(createCollectionRequest, exchange);
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteCollection(UUID collectionId, ServerWebExchange exchange) {
        return CollectionsApi.super.deleteCollection(collectionId, exchange);
    }

    @Override
    public Mono<ResponseEntity<Collection>> getCollectionById(UUID collectionId, ServerWebExchange exchange) {
        return CollectionsApi.super.getCollectionById(collectionId, exchange);
    }

    @Override
    public Mono<ResponseEntity<Flux<Collection>>> getCollections(ServerWebExchange exchange) {
        return CollectionsApi.super.getCollections(exchange);
    }

    @Override
    public Mono<ResponseEntity<Collection>> updateCollection(UUID collectionId, Mono<UpdateCollectionRequest> updateCollectionRequest, ServerWebExchange exchange) {
        return CollectionsApi.super.updateCollection(collectionId, updateCollectionRequest, exchange);
    }
}
