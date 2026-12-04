package com.egg.repository;

import java.util.List;

import com.egg.model.ReportedBook;

public interface ReportedBookRepository {
    List<ReportedBook> findAll();

    ReportedBook save(ReportedBook report);
    boolean deleteById(String reportId);
}
