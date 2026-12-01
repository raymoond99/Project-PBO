package com.eventify.eventify.controller;

import com.eventify.eventify.entity.Event;
import com.eventify.eventify.service.EventService;
import com.eventify.eventify.service.TicketService;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.Optional;

@Controller
@RequestMapping("/events")
public class EventController {

    private final EventService eventService;
    private final TicketService ticketService;

    public EventController(
            EventService eventService,
            TicketService ticketService) {
        this.eventService = eventService;
        this.ticketService = ticketService;
    }

    @GetMapping
    public String getAllEvents(Model model) {
        model.addAttribute(
                "events",
                eventService.getPublishedEvents()
        );

        return "events/list";
    }

    @GetMapping("/{id}")
    public String getEventDetail(
            @PathVariable Long id,
            Model model) {

        Optional<Event> event = eventService.getEventById(id);

        if (event.isEmpty() ||
                event.get().getStatus() == null ||
                !event.get().getStatus().name().equals("PUBLISHED")) {
            return "redirect:/events";
        }

        model.addAttribute("event", event.get());

        model.addAttribute(
                "tickets",
                ticketService.getAvailableTickets(id)
        );

        return "events/detail";
    }
}