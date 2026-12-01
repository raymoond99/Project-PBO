package com.eventify.eventify.service;

import com.eventify.eventify.entity.TicketInstance;
import com.eventify.eventify.enums.TicketStatus;
import com.eventify.eventify.repository.TicketInstanceRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class TicketInstanceService {

    private final TicketInstanceRepository ticketInstanceRepository;

    public TicketInstanceService(TicketInstanceRepository ticketInstanceRepository) {
        this.ticketInstanceRepository = ticketInstanceRepository;
    }

    public List<TicketInstance> getAllTickets() {
        return ticketInstanceRepository.findAll();
    }

    public Optional<TicketInstance> getTicketById(Long id) {
        return ticketInstanceRepository.findById(id);
    }

    public Optional<TicketInstance> getTicketByCode(String ticketCode) {
        return ticketInstanceRepository.findByTicketCode(ticketCode);
    }

    public List<TicketInstance> getTicketsByBooking(Long bookingId) {
        return ticketInstanceRepository.findByBookingId(bookingId);
    }

    public List<TicketInstance> getTicketsByStatus(TicketStatus status) {
        return ticketInstanceRepository.findByStatus(status);
    }

    public TicketInstance saveTicket(TicketInstance ticket) {
        return ticketInstanceRepository.save(ticket);
    }
}