package com.eventify.eventify.service;

import com.eventify.eventify.entity.Transaction;
import com.eventify.eventify.enums.PaymentStatus;
import com.eventify.eventify.repository.TransactionRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;

    public TransactionService(TransactionRepository transactionRepository) {
        this.transactionRepository = transactionRepository;
    }

    public List<Transaction> getAllTransactions() {
        return transactionRepository.findAll();
    }

    public Optional<Transaction> getTransactionById(Long id) {
        return transactionRepository.findById(id);
    }

    public Optional<Transaction> getTransactionByCode(String transactionCode) {
        return transactionRepository.findByTransactionCode(transactionCode);
    }

    public Optional<Transaction> getTransactionByBooking(Long bookingId) {
        return transactionRepository.findByBookingId(bookingId);
    }

    public List<Transaction> getTransactionsByStatus(PaymentStatus status) {
        return transactionRepository.findByStatus(status);
    }

    public Transaction saveTransaction(Transaction transaction) {
        return transactionRepository.save(transaction);
    }
}