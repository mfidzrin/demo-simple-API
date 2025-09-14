package com.example.demo.service.impl;

import com.example.demo.adapter.ForexAdapter;
import com.example.demo.entity.Collection;
import com.example.demo.model.CreateCollectionRequest;
import com.example.demo.model.UpdateCollectionRequest;
import com.example.demo.repository.CollectionRepository;
import com.example.demo.service.CollectionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.OffsetDateTime;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class CollectionServiceImpl implements CollectionService {

    private final CollectionRepository collectionRepository;
    private final ForexAdapter forexAdapter;

    @Override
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
    public Mono<com.example.demo.model.Collection> createCollection(CreateCollectionRequest request) {
        Collection entityBase = Collection.builder()
                .id(UUID.randomUUID())
                .name(request.getName())
                .amount(BigDecimal.valueOf(request.getAmount()))
                .currency(request.getCurrency())
                .status("PENDING")
                .createdAt(LocalDateTime.now())
                .updatedAt(LocalDateTime.now())
                .isDeleted(false)
                .build();

        if (request.getExchangeCurrency() != null) {
            return forexAdapter.getExchangeRate(request.getCurrency(), request.getExchangeCurrency())
                    .map(exchangeRate -> {
                        BigDecimal exchangeAmount = entityBase.getAmount().multiply(exchangeRate);
                        entityBase.setExchangeAmount(exchangeAmount);
                        entityBase.setExchangeCurrency(request.getExchangeCurrency());
                        return entityBase;
                    })
                    .flatMap(collectionRepository::save)
                    .map(this::mapToModel);
        }

        return collectionRepository.save(entityBase)
                .map(this::mapToModel);
    }

    @Override
    public Mono<com.example.demo.model.Collection> updateCollection(UUID collectionId, UpdateCollectionRequest request) {
        return collectionRepository.findById(collectionId)
                .flatMap(existingCollection -> {

                    if (request.getName() != null) {
                        existingCollection.setName(request.getName());
                    }
                    if (request.getAmount() != null) {
                        existingCollection.setAmount(BigDecimal.valueOf(request.getAmount()));
                    }
                    existingCollection.setStatus("UPDATED");

                    return collectionRepository.save(existingCollection);
                })
                .map(this::mapToModel);
    }

    @Override
    public Mono<Void> deleteCollection(UUID collectionId) {
        return collectionRepository.deleteById(collectionId);
    }

    private com.example.demo.model.Collection mapToModel(Collection entity) {
        com.example.demo.model.Collection model = new com.example.demo.model.Collection()
                .id(entity.getId())
                .name(entity.getName())
                .amount(entity.getAmount().doubleValue())
                .currency(entity.getCurrency())
                .status(com.example.demo.model.Collection.StatusEnum.fromValue(entity.getStatus()))
                .createdAt(OffsetDateTime.from(entity.getCreatedAt()));
        
        if (entity.getUpdatedAt() != null) {
            model.updatedAt(OffsetDateTime.from(entity.getUpdatedAt()));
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