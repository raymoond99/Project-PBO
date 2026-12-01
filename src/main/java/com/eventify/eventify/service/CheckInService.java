package com.eventify.eventify.service;

import com.eventify.eventify.entity.TicketInstance;
import com.eventify.eventify.enums.BookingStatus;
import com.eventify.eventify.enums.TicketStatus;
import com.eventify.eventify.repository.TicketInstanceRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
public class CheckInService implements CheckIn {

    private final TicketInstanceRepository ticketInstanceRepository;

    public CheckInService(
            TicketInstanceRepository ticketInstanceRepository) {
        this.ticketInstanceRepository = ticketInstanceRepository;
    }

    @Override
    @Transactional
    public boolean validateTicket(TicketInstance ticket) {

        if (ticket == null || ticket.getTicketCode() == null) {
            return false;
        }

        TicketInstance storedTicket =
                ticketInstanceRepository.findByTicketCodeWithLock(
                        ticket.getTicketCode()
                ).orElse(null);

        if (storedTicket == null) {
            return false;
        }

        if (storedTicket.getStatus() != TicketStatus.AVAILABLE) {
            return false;
        }

        if (storedTicket.getBooking() == null ||
                storedTicket.getBooking().getStatus()
                        != BookingStatus.CONFIRMED) {
            return false;
        }

        storedTicket.setStatus(TicketStatus.USED);
        storedTicket.setUsedAt(LocalDateTime.now());

        return true;
    }
}