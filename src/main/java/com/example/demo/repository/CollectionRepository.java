package com.example.demo.repository;

import com.example.demo.entity.Collection;
import org.springframework.data.r2dbc.repository.Query;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.UUID;

@Repository
public interface CollectionRepository extends R2dbcRepository<Collection, UUID> {

    @Query("SELECT * FROM collections WHERE is_deleted = 0")
    Flux<Collection> findAllActive();

    @Query("SELECT * FROM collections WHERE id = :id AND is_deleted = 0")
    Mono<Collection> findByIdAndNotDeleted(UUID id);

    @Query("SELECT * FROM collections WHERE status = :status AND is_deleted = 0")
    Flux<Collection> findByStatusAndNotDeleted(String status);

    @Query("SELECT * FROM collections WHERE currency = :currency AND is_deleted = 0")
    Flux<Collection> findByCurrencyAndNotDeleted(String currency);

    @Query("UPDATE collections SET is_deleted = 1, deleted_at = GETUTCDATE(), deleted_by = :deletedBy WHERE id = :id")
    Mono<Void> softDeleteById(UUID id, String deletedBy);
}