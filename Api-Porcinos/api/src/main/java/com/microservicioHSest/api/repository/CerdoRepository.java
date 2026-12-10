package com.microservicioHSest.api.repository;

import com.microservicioHSest.api.model.Cerdo;

import java.util.List;
import java.util.Optional;

public interface CerdoRepository {
    List<Cerdo> findAll(int page, int size);
    long count();
    Optional<Cerdo> findById(int id);
    boolean existsById(int id);
    Cerdo save(Cerdo cerdo);
    int update(Cerdo cerdo);
    int deleteById(int id);
}
