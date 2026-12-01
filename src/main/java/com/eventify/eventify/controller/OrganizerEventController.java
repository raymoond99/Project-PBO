package com.eventify.eventify.controller;

import com.eventify.eventify.entity.Event;
import com.eventify.eventify.entity.Organizer;
import com.eventify.eventify.enums.EventStatus;
import com.eventify.eventify.repository.OrganizerRepository;
import com.eventify.eventify.service.EventService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class OrganizerEventController {

    private final EventService eventService;
    private final OrganizerRepository organizerRepository;

    public OrganizerEventController(
            EventService eventService,
            OrganizerRepository organizerRepository) {
        this.eventService = eventService;
        this.organizerRepository = organizerRepository;
    }

    @GetMapping("/organizer/events")
    public String showMyEvents(
            Authentication authentication,
            Model model) {

        Organizer organizer = getCurrentOrganizer(authentication);

        model.addAttribute(
                "events",
                eventService.getEventsByOrganizer(organizer.getId()));

        return "organizer/events/list";
    }

    @GetMapping("/organizer/events/create")
    public String showCreateEventForm(Model model) {
        model.addAttribute("event", new Event());
        return "organizer/events/create";
    }

    @PostMapping("/organizer/events/create")
    public String createEvent(
            @ModelAttribute("event") Event event,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Organizer organizer = getCurrentOrganizer(authentication);
            eventService.createEvent(event, organizer);
            redirectAttributes.addFlashAttribute("success", "Event created as DRAFT.");
            return "redirect:/organizer/events";
        } catch (IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
            return "redirect:/organizer/events/create";
        }
    }

    @PostMapping("/organizer/events/{id}/status")
    public String changeEventStatus(
            @PathVariable Long id,
            @RequestParam EventStatus status,
            Authentication authentication,
            RedirectAttributes redirectAttributes) {

        try {
            Organizer organizer = getCurrentOrganizer(authentication);
            eventService.updateEventStatus(id, organizer.getId(), status);
            redirectAttributes.addFlashAttribute("success", "Event status updated to " + status + ".");
        } catch (IllegalArgumentException | IllegalStateException e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/organizer/events";
    }

    private Organizer getCurrentOrganizer(Authentication authentication) {
        return organizerRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Organizer not found"));
    }
}