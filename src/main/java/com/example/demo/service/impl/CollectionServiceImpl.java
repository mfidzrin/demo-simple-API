package com.example.demo.service.impl;

import com.example.demo.adapter.ForexAdapter;
import com.example.demo.entity.Collection;
import com.example.demo.model.CreateCollectionRequest;
import com.example.demo.model.UpdateCollectionRequest;
import com.example.demo.repository.CollectionRepository;
import com.example.demo.service.CollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.apache.commons.lang3.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionRepository collectionRepository;
    private final ForexAdapter forexAdapter;

    @Override
    @Transactional(readOnly = true)
    public Flux<com.example.demo.model.Collection> getAllCollections() {
        return collectionRepository.findAll()
                .map(this::mapToModel);
    }

    @Override
    public Mono<com.example.demo.model.Collection> getCollectionById(UUID collectionId) {
        return collectionRepository.findById(collectionId)
                .map(this::mapToModel);
    }

    @Override
    @Transactional
    public Mono<com.example.demo.model.Collection> createCollection(CreateCollectionRequest request) {
        UUID collectionId = UUID.randomUUID();
        log.info("Business: Creating new collection [{}] - Amount: {} {}, Name: '{}'", 
                collectionId, request.getAmount(), request.getCurrency(), request.getName());
        
        Collection entityBase = Collection.builder()
                .id(collectionId)
                .name(request.getName())
                .amount(BigDecimal.valueOf(request.getAmount()))
                .currency(request.getCurrency())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        if (StringUtils.isNotBlank(request.getExchangeCurrency())) {
            log.info("Business: Collection [{}] requires currency conversion {} -> {}", 
                    collectionId, request.getCurrency(), request.getExchangeCurrency());
            
            return forexAdapter.getExchangeRate(request.getCurrency(), request.getExchangeCurrency())
                    .map(exchangeRate -> {
                        BigDecimal exchangeAmount = entityBase.getAmount().multiply(exchangeRate);
                        entityBase.setExchangeAmount(exchangeAmount);
                        entityBase.setExchangeCurrency(request.getExchangeCurrency());
                        
                        log.info("Business: Collection [{}] converted {} {} to {} {} (rate: {})", 
                                collectionId, request.getAmount(), request.getCurrency(), 
                                exchangeAmount, request.getExchangeCurrency(), exchangeRate);
                        return entityBase;
                    })
                    .flatMap(collectionRepository::save)
                    .doOnSuccess(_ -> log.info("Business: Collection [{}] created with multi-currency support", collectionId))
                    .map(this::mapToModel);
        }

        return collectionRepository.save(entityBase)
                .doOnSuccess(_ -> log.info("Business: Collection [{}] created successfully", collectionId))
                .map(this::mapToModel);
    }

    @Override
    @Transactional
    public Mono<com.example.demo.model.Collection> updateCollection(UUID collectionId, UpdateCollectionRequest request) {
        log.info("Business: Updating collection [{}]", collectionId);
        
        return collectionRepository.findById(collectionId)
                .flatMap(existingCollection -> {
                    StringBuilder changes = new StringBuilder();
                    
                    if (request.getName() != null) {
                        changes.append(String.format("name: '%s' -> '%s'; ", existingCollection.getName(), request.getName()));
                        existingCollection.setName(request.getName());
                    }
                    if (request.getAmount() != null) {
                        changes.append(String.format("amount: %s -> %s; ", existingCollection.getAmount(), request.getAmount()));
                        existingCollection.setAmount(BigDecimal.valueOf(request.getAmount()));
                    }
                    if (request.getStatus() != null) {
                        changes.append(String.format("status: %s -> %s; ", existingCollection.getStatus(), request.getStatus()));
                        existingCollection.setStatus(request.getStatus().name());
                    }
                    
                    if (!changes.isEmpty()) {
                        log.info("Business: Collection [{}] changes: {}", collectionId, changes);
                    }
                    
                    existingCollection.setUpdatedAt(LocalDateTime.now());
                    return collectionRepository.save(existingCollection);
                })
                .doOnSuccess(_ -> log.info("Business: Collection [{}] updated successfully", collectionId))
                .map(this::mapToModel);
    }

    @Override
    public Mono<Void> deleteCollection(UUID collectionId) {
        log.warn("Business: Deleting collection [{}] - permanent data removal", collectionId);
        
        return collectionRepository.findById(collectionId)
                .doOnNext(collection -> log.info("Business: Collection [{}] found for deletion - Amount: {} {}, Status: {}", 
                        collectionId, collection.getAmount(), collection.getCurrency(), collection.getStatus()))
                .then(collectionRepository.deleteById(collectionId))
                .doOnSuccess(result -> log.info("Business: Collection [{}] permanently deleted", collectionId));
    }

    private com.example.demo.model.Collection mapToModel(Collection entity) {
        com.example.demo.model.Collection model = new com.example.demo.model.Collection()
                .id(entity.getId())
                .name(entity.getName())
                .amount(entity.getAmount().doubleValue())
                .currency(entity.getCurrency())
                .status(com.example.demo.model.Collection.StatusEnum.fromValue(entity.getStatus()))
                .createdAt(OffsetDateTime.of(entity.getCreatedAt(), ZoneOffset.UTC));
        
        if (entity.getUpdatedAt() != null) {
            model.updatedAt(OffsetDateTime.of(entity.getUpdatedAt(), ZoneOffset.UTC));
        }
        
        if (entity.getExchangeCurrency() != null) {
            model.exchangeCurrency(entity.getExchangeCurrency());
        }
        
        if (entity.getExchangeAmount() != null) {
            model.exchangeAmount(entity.getExchangeAmount().doubleValue());
        }
        
        return model;
    }
}