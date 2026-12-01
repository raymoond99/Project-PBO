package com.eventify.eventify.service;

import com.eventify.eventify.entity.Booking;
import com.eventify.eventify.entity.Event;
import com.eventify.eventify.entity.Ticket;
import com.eventify.eventify.entity.Transaction;
import com.eventify.eventify.enums.BookingStatus;
import com.eventify.eventify.enums.PaymentStatus;
import com.eventify.eventify.repository.BookingRepository;
import com.eventify.eventify.repository.EventRepository;
import com.eventify.eventify.repository.TicketRepository;
import com.eventify.eventify.repository.TransactionRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
public class DashboardService {

    private final EventRepository eventRepository;
    private final BookingRepository bookingRepository;
    private final TicketRepository ticketRepository;
    private final TransactionRepository transactionRepository;

    public DashboardService(
            EventRepository eventRepository,
            BookingRepository bookingRepository,
            TicketRepository ticketRepository,
            TransactionRepository transactionRepository) {

        this.eventRepository = eventRepository;
        this.bookingRepository = bookingRepository;
        this.ticketRepository = ticketRepository;
        this.transactionRepository = transactionRepository;
    }

    // General Dashboard Statistics

    public long getTotalEvents() {
        return eventRepository.count();
    }

    public long getTotalBookings() {
        return bookingRepository.count();
    }

    public long getTotalTicketsSold() {
        return bookingRepository.findByStatus(BookingStatus.CONFIRMED)
                .stream()
                .mapToLong(Booking::getQuantity)
                .sum();
    }

    public long getTotalSuccessfulTransactions() {
        return transactionRepository.findByStatus(PaymentStatus.SUCCESS)
                .size();
    }

    public BigDecimal getTotalRevenue() {
        return transactionRepository.findByStatus(PaymentStatus.SUCCESS)
                .stream()
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    // Event-Specific Dashboard Statistics

    public long getEventBookingCount(Long eventId) {
        return bookingRepository.findByEventId(eventId)
                .size();
    }

    public long getEventTicketsSold(Long eventId) {
        return bookingRepository.findByEventId(eventId)
                .stream()
                .filter(booking ->
                        booking.getStatus() == BookingStatus.CONFIRMED)
                .mapToLong(Booking::getQuantity)
                .sum();
    }

    public long getEventRemainingStock(Long eventId) {
        return ticketRepository.findByEventId(eventId)
                .stream()
                .mapToLong(Ticket::getStock)
                .sum();
    }

    public BigDecimal getEventRevenue(Long eventId) {
        return transactionRepository.findByStatus(PaymentStatus.SUCCESS)
                .stream()
                .filter(transaction ->
                        transaction.getBooking() != null &&
                        transaction.getBooking().getEvent() != null &&
                        transaction.getBooking().getEvent().getId()
                                .equals(eventId))
                .map(Transaction::getAmount)
                .filter(amount -> amount != null)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }
}