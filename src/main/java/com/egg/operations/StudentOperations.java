package com.egg.operations;

import com.egg.model.Student;
import com.egg.model.Transaction;
import com.egg.model.Meeting;

import com.egg.repository.StudentRepository;
import com.egg.repository.BookRepository;
import com.egg.repository.TransactionRepository;

import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.List;

/** Student account data operations, delegated to the repositories. */
@Component
public class StudentOperations {
    private final StudentRepository studentRepository;
    private final BookRepository bookRepository;
    private final TransactionRepository transactionRepository;

    public StudentOperations(
            StudentRepository studentRepository,
            BookRepository bookRepository,
            TransactionRepository transactionRepository) {

        this.studentRepository = studentRepository;
        this.bookRepository = bookRepository;
        this.transactionRepository = transactionRepository;
    }

    public Optional<Student> findByEmail(String email) {
        return studentRepository.findByEmail(email);
    }

    public Student save(Student student) {
        return studentRepository.save(student);
    }

    public boolean deleteByEmail(String email) {
        return email != null && studentRepository.deleteByEmail(email) > 0;
    }

    public void deleteStudentBooks(String email) {
        bookRepository.deleteBySellerEmail(email);
    }



    public List<Transaction> findStudentTransactions(String studentId) {
        return transactionRepository.findAll()
                .stream()
                .filter(transaction ->
                        studentId.equals(transaction.getBuyerId()) ||
                        studentId.equals(transaction.getSellerId()))
                .toList();
    }

    public Optional<Meeting> findMeetingByTransactionId(String transactionId) {
        return transactionRepository.findMeetingByTransactionId(transactionId);
    }

    public void deleteStudentTransaction(String transactionId) {
        transactionRepository.deleteById(transactionId);
    }
}