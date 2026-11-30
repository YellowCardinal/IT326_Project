package com.egg.repository;

import com.egg.model.ReportedBook;

import java.util.List;

public interface ReportedBookRepository {
    List<ReportedBook> findAll();

    boolean deleteById(String reportId);
}
