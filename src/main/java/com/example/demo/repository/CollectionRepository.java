package com.example.demo.repository;

import com.example.demo.entity.Collection;
import org.springframework.data.r2dbc.repository.R2dbcRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface CollectionRepository extends R2dbcRepository<Collection, UUID> {
}