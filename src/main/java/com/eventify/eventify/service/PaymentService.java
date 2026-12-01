package com.eventify.eventify.service;

import com.eventify.eventify.entity.*;
import com.eventify.eventify.enums.*;
import com.eventify.eventify.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class PaymentService {

    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final TicketInstanceRepository ticketInstanceRepository;
    private final TransactionRepository transactionRepository;

    public PaymentService(
            BookingRepository bookingRepository,
            TicketRepository ticketRepository,
            TicketInstanceRepository ticketInstanceRepository,
            TransactionRepository transactionRepository) {

        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.ticketInstanceRepository = ticketInstanceRepository;
        this.transactionRepository = transactionRepository;
    }

    @Transactional
    public Transaction processPayment(Long bookingId, String paymentMethod) {

        // 1. Find booking
        Booking booking = bookingRepository.findById(bookingId)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Booking not found"));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Booking is not available for payment");
        }

        // 2. Validate ticket category and lock its stock
        Ticket ticket = ticketRepository.findByIdWithLock(
                booking.getTicket().getId()
        ).orElseThrow(() -> new IllegalArgumentException(
                "Ticket category not found"));

        if (booking.getQuantity() == null || booking.getQuantity() <= 0) {
            throw new IllegalArgumentException("Invalid ticket quantity");
        }

        if (ticket.getStock() == null ||
                ticket.getStock() < booking.getQuantity()) {
            throw new IllegalStateException("Insufficient ticket stock");
        }

        // 3. Validate event status
        if (booking.getEvent().getStatus() != EventStatus.PUBLISHED) {
            throw new IllegalStateException("Event is not available");
        }

        // 4. Validate Early Bird sale period
        if (ticket instanceof EarlyBirdTicket &&
                ticket.getSaleEndDate() != null &&
                LocalDateTime.now().isAfter(ticket.getSaleEndDate())) {

            throw new IllegalStateException(
                    "Early Bird ticket sale has ended");
        }

        // 5. Calculate total payment
        BigDecimal unitPrice = ticket.calculatePrice();

        BigDecimal totalAmount = unitPrice.multiply(
                BigDecimal.valueOf(booking.getQuantity())
        );

        booking.setTotalPrice(totalAmount);

        // 6. Select payment method
        PaymentMethod selectedPayment;

        if ("CASH".equalsIgnoreCase(paymentMethod)) {
            selectedPayment = new CashPayment();
        } else if ("TRANSFER".equalsIgnoreCase(paymentMethod)) {
            selectedPayment = new TransferPayment();
        } else {
            throw new IllegalArgumentException(
                    "Unsupported payment method");
        }

        // 7. Process payment
        PaymentStatus paymentStatus =
                selectedPayment.processPayment(totalAmount);

        // 8. Create transaction record
        Transaction transaction = new Transaction();

        transaction.setTransactionCode(
                "TRX-" + UUID.randomUUID()
        );
        transaction.setAmount(totalAmount);
        transaction.setPaymentMethod(paymentMethod.toUpperCase());
        transaction.setStatus(paymentStatus);
        transaction.setPaymentDate(LocalDateTime.now());
        transaction.setBooking(booking);

        transactionRepository.save(transaction);

        // 9. Stop if payment failed
        if (paymentStatus == PaymentStatus.FAILED) {
            return transaction;
        }

        // 10. Reduce ticket stock
        ticket.setStock(ticket.getStock() - booking.getQuantity());

        // 11. Confirm booking
        booking.setStatus(BookingStatus.CONFIRMED);

        // 12. Generate individual tickets
        for (int i = 0; i < booking.getQuantity(); i++) {

            String ticketCode = "TKT-" + UUID.randomUUID();

            TicketInstance ticketInstance =
                    new TicketInstance(ticketCode, booking);

            ticketInstanceRepository.save(ticketInstance);
        }

        return transaction;
    }
}