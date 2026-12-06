package com.egg.repository;

import com.egg.model.Admin;

import java.util.List;
import java.util.Optional;

/** Data access operations for admin documents. */
public abstract class AdminRepository {

    public abstract Admin save(Admin admin);

    public abstract Optional<Admin> findById(String id);

    public abstract Optional<Admin> findByEmail(String email);

    public abstract List<Admin> findAll();

    public abstract void deleteById(String id);
}
