package com.eventify.eventify.controller;

import com.eventify.eventify.entity.Ticket;
import com.eventify.eventify.enums.EventStatus;
import com.eventify.eventify.service.TicketService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.Optional;

@Controller
@RequestMapping("/bookings")
public class BookingController {

    private final TicketService ticketService;

    public BookingController(TicketService ticketService) {
        this.ticketService = ticketService;
    }

    @GetMapping("/create")
    public String showBookingForm(
            @RequestParam Long ticketId,
            Model model) {

        Optional<Ticket> ticket =
                ticketService.getTicketById(ticketId);

        if (ticket.isEmpty() ||
                ticket.get().getStock() == null ||
                ticket.get().getStock() <= 0 ||
                ticket.get().getEvent() == null ||
                ticket.get().getEvent().getStatus() != EventStatus.PUBLISHED) {

            return "redirect:/events";
        }

        model.addAttribute("ticket", ticket.get());

        return "bookings/create";
    }
}