package com.egg.repository;

import com.egg.model.ReportedBook;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.stereotype.Repository;
import com.mongodb.client.result.DeleteResult;

import java.util.List;

import static org.springframework.data.mongodb.core.query.Criteria.where;

@Repository
public class MongoReportedBookRepository implements ReportedBookRepository {
    private final MongoTemplate mongoTemplate;

    public MongoReportedBookRepository(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }

    @Override
    public List<ReportedBook> findAll() {
        return mongoTemplate.findAll(ReportedBook.class);
    }


    @Override
    public ReportedBook save(ReportedBook report) {
        return mongoTemplate.save(report);
    }

    @Override
    public boolean deleteById(String reportId) {
        DeleteResult result = mongoTemplate.remove(
                new Query(where("reportId").is(reportId)), ReportedBook.class);
        return result.getDeletedCount() > 0;
    }
}
