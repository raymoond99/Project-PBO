package com.eventify.eventify.repository;

import com.eventify.eventify.entity.Transaction;
import com.eventify.eventify.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    Optional<Transaction> findByTransactionCode(String transactionCode);

    Optional<Transaction> findByBookingId(Long bookingId);

    List<Transaction> findByStatus(PaymentStatus status);

    boolean existsByTransactionCode(String transactionCode);
}