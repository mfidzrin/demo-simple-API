package com.example.demo.controller;

import com.example.demo.api.CollectionsApi;
import com.example.demo.model.Collection;
import com.example.demo.model.CreateCollectionRequest;
import com.example.demo.model.UpdateCollectionRequest;
import com.example.demo.service.CollectionService;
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

    private final CollectionService collectionService;

    @Override
    public Mono<ResponseEntity<Collection>> createCollection(Mono<CreateCollectionRequest> createCollectionRequest, ServerWebExchange exchange) {
        return createCollectionRequest
                .flatMap(collectionService::createCollection)
                .map(collection -> ResponseEntity.status(201).body(collection))
                .doOnSuccess(response -> log.info("Collection created successfully with ID: {}", response.getBody().getId()))
                .doOnError(error -> log.error("Failed to create collection", error));
    }

    @Override
    public Mono<ResponseEntity<Void>> deleteCollection(UUID collectionId, ServerWebExchange exchange) {
        return collectionService.deleteCollection(collectionId)
                .then(Mono.just(ResponseEntity.noContent().<Void>build()))
                .doOnSuccess(_ -> log.info("Collection deleted successfully with ID: {}", collectionId))
                .doOnError(error -> log.error("Failed to delete collection with ID: {}", collectionId, error));
    }

    @Override
    public Mono<ResponseEntity<Collection>> getCollectionById(UUID collectionId, ServerWebExchange exchange) {
        return collectionService.getCollectionById(collectionId)
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
                .doOnNext(response -> {
                    if (response.getStatusCode().is2xxSuccessful()) {
                        log.info("Collection retrieved successfully with ID: {}", collectionId);
                    } else {
                        log.warn("Collection not found with ID: {}", collectionId);
                    }
                })
                .doOnError(error -> log.error("Failed to retrieve collection with ID: {}", collectionId, error));
    }

    @Override
    public Mono<ResponseEntity<Flux<Collection>>> getCollections(ServerWebExchange exchange) {
        Flux<Collection> collections = collectionService.getAllCollections();
        return Mono.just(ResponseEntity.ok(collections))
                .doOnSuccess(response -> log.info("Retrieved all collections successfully"))
                .doOnError(error -> log.error("Failed to retrieve collections", error));
    }

    @Override
    public Mono<ResponseEntity<Collection>> updateCollection(UUID collectionId, Mono<UpdateCollectionRequest> updateCollectionRequest, ServerWebExchange exchange) {
        return updateCollectionRequest
                .flatMap(request -> collectionService.updateCollection(collectionId, request))
                .map(ResponseEntity::ok)
                .switchIfEmpty(Mono.just(ResponseEntity.notFound().build()))
                .doOnNext(response -> {
                    if (response.getStatusCode().is2xxSuccessful()) {
                        log.info("Collection updated successfully with ID: {}", collectionId);
                    } else {
                        log.warn("Collection not found for update with ID: {}", collectionId);
                    }
                })
                .doOnError(error -> log.error("Failed to update collection with ID: {}", collectionId, error));
    }
}
