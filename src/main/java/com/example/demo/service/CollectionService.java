package com.example.demo.service;

import com.example.demo.model.Collection;
import com.example.demo.model.CreateCollectionRequest;
import com.example.demo.model.UpdateCollectionRequest;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

public interface CollectionService {
    
    Flux<Collection> getAllCollections();
    
    Mono<Collection> getCollectionById(UUID collectionId);
    
    Mono<Collection> createCollection(CreateCollectionRequest request);
    
    Mono<Collection> updateCollection(UUID collectionId, UpdateCollectionRequest request);
    
    Mono<Void> deleteCollection(UUID collectionId);
}