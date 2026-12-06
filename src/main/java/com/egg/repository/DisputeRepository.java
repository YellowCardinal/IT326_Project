package com.egg.repository;

import com.egg.model.Dispute;
import java.util.List;
import java.util.Optional;

/** Data access operations for dispute documents in the disputes collection. */
public abstract class DisputeRepository {

    public abstract Dispute save(Dispute dispute);

    public abstract Optional<Dispute> findById(String id);

    public abstract List<Dispute> findAll();

    public abstract void deleteById(String id);
}
