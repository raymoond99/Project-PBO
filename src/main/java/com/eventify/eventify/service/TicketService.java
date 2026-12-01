package com.eventify.eventify.service;

import com.eventify.eventify.entity.EarlyBirdTicket;
import com.eventify.eventify.entity.Event;
import com.eventify.eventify.entity.RegularTicket;
import com.eventify.eventify.entity.Ticket;
import com.eventify.eventify.entity.VIPTicket;
import com.eventify.eventify.enums.EventStatus;
import com.eventify.eventify.repository.EventRepository;
import com.eventify.eventify.repository.TicketRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
public class TicketService {

    private final TicketRepository ticketRepository;
    private final EventRepository eventRepository;

    public TicketService(
            TicketRepository ticketRepository,
            EventRepository eventRepository) {
        this.ticketRepository = ticketRepository;
        this.eventRepository = eventRepository;
    }

    public List<Ticket> getAllTickets() {
        return ticketRepository.findAll();
    }

    public Optional<Ticket> getTicketById(Long id) {
        return ticketRepository.findById(id);
    }

    public List<Ticket> getTicketsByEvent(Long eventId) {
        return ticketRepository.findByEventId(eventId);
    }

    public List<Ticket> getAvailableTickets(Long eventId) {
        LocalDateTime now = LocalDateTime.now();
        return ticketRepository.findByEventIdAndStockGreaterThan(eventId, 0)
                .stream()
                .filter(ticket -> !(ticket instanceof EarlyBirdTicket)
                        || ticket.getSaleEndDate() == null
                        || !now.isAfter(ticket.getSaleEndDate()))
                .toList();
    }

    @Transactional
    public Ticket createTicketForEvent(
            Long eventId,
            Long organizerId,
            String ticketType,
            String categoryName,
            BigDecimal price,
            Integer stock,
            LocalDateTime saleEndDate,
            String benefits,
            BigDecimal discountPercentage) {

        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (event.getOrganizer() == null || !event.getOrganizer().getId().equals(organizerId)) {
            throw new IllegalStateException("You are not authorized to manage tickets for this event");
        }

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new IllegalStateException("Cannot add tickets to a cancelled or completed event");
        }

        if (categoryName == null || categoryName.isBlank()) {
            throw new IllegalArgumentException("Category name is required");
        }
        if (price == null || price.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Price must be 0 or greater");
        }
        if (stock == null || stock <= 0) {
            throw new IllegalArgumentException("Stock must be at least 1");
        }

        Ticket ticket;
        if ("VIP".equalsIgnoreCase(ticketType)) {
            VIPTicket vip = new VIPTicket();
            vip.setBenefits(benefits != null ? benefits.trim() : "");
            ticket = vip;
        } else if ("EARLY_BIRD".equalsIgnoreCase(ticketType)) {
            if (discountPercentage == null
                    || discountPercentage.compareTo(BigDecimal.ZERO) <= 0
                    || discountPercentage.compareTo(new BigDecimal("100")) > 0) {
                throw new IllegalArgumentException("Discount percentage must be between 1 and 100");
            }
            EarlyBirdTicket earlyBird = new EarlyBirdTicket();
            earlyBird.setDiscountPercentage(discountPercentage);
            earlyBird.setSaleEndDate(saleEndDate);
            ticket = earlyBird;
        } else {
            ticket = new RegularTicket();
        }

        ticket.setCategoryName(categoryName.trim());
        ticket.setPrice(price);
        ticket.setStock(stock);
        ticket.setEvent(event);

        return ticketRepository.save(ticket);
    }

    @Transactional
    public void deleteTicketForOrganizer(Long ticketId, Long organizerId) {
        Ticket ticket = ticketRepository.findById(ticketId)
                .orElseThrow(() -> new IllegalArgumentException("Ticket not found"));

        if (ticket.getEvent() == null
                || ticket.getEvent().getOrganizer() == null
                || !ticket.getEvent().getOrganizer().getId().equals(organizerId)) {
            throw new IllegalStateException("You are not authorized to delete this ticket");
        }

        ticketRepository.delete(ticket);
    }

    public Ticket saveTicket(Ticket ticket) {
        return ticketRepository.save(ticket);
    }

    public void deleteTicket(Long id) {
        ticketRepository.deleteById(id);
    }
}