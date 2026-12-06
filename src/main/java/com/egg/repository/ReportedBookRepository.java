package com.egg.repository;

import java.util.List;

import com.egg.model.ReportedBook;

public abstract class ReportedBookRepository {
    public abstract List<ReportedBook> findAll();

    public abstract ReportedBook save(ReportedBook report);
    public abstract boolean deleteById(String reportId);
}
