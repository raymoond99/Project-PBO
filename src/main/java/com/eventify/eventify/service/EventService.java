package com.eventify.eventify.service;

import com.eventify.eventify.entity.Event;
import com.eventify.eventify.entity.Organizer;
import com.eventify.eventify.enums.EventStatus;
import com.eventify.eventify.repository.EventRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
public class EventService {

    private final EventRepository eventRepository;

    public EventService(EventRepository eventRepository) {
        this.eventRepository = eventRepository;
    }

    public List<Event> getAllEvents() {
        return eventRepository.findAll();
    }

    public List<Event> getPublishedEvents() {
        return eventRepository.findByStatus(EventStatus.PUBLISHED);
    }

    public List<Event> getEventsByOrganizer(Long organizerId) {
        return eventRepository.findByOrganizerId(organizerId);
    }

    public Optional<Event> getEventById(Long id) {
        return eventRepository.findById(id);
    }

    public List<Event> searchEvents(String keyword) {
        return eventRepository.findByTitleContainingIgnoreCase(keyword);
    }

    @Transactional
    public Event createEvent(Event event, Organizer organizer) {
        if (event.getStartDate() != null && event.getEndDate() != null
                && !event.getEndDate().isAfter(event.getStartDate())) {
            throw new IllegalArgumentException("End date must be after start date");
        }

        event.setOrganizer(organizer);
        event.setStatus(EventStatus.DRAFT);
        return eventRepository.save(event);
    }

    @Transactional
    public Event updateEventStatus(Long eventId, Long organizerId, EventStatus newStatus) {
        Event event = eventRepository.findById(eventId)
                .orElseThrow(() -> new IllegalArgumentException("Event not found"));

        if (event.getOrganizer() == null || !event.getOrganizer().getId().equals(organizerId)) {
            throw new IllegalStateException("You are not authorized to manage this event");
        }

        if (event.getStatus() == EventStatus.CANCELLED || event.getStatus() == EventStatus.COMPLETED) {
            throw new IllegalStateException("Cannot change status of a cancelled or completed event");
        }

        event.setStatus(newStatus);
        return eventRepository.save(event);
    }

    public Event saveEvent(Event event) {
        return eventRepository.save(event);
    }

    public void deleteEvent(Long id) {
        eventRepository.deleteById(id);
    }
}