
package com.eventify.eventify.service;

import com.eventify.eventify.entity.Organizer;
import com.eventify.eventify.repository.OrganizerRepository;
import com.eventify.eventify.repository.UserRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class OrganizerService {

    private final OrganizerRepository organizerRepository;
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public OrganizerService(
            OrganizerRepository organizerRepository,
            UserRepository userRepository,
            PasswordEncoder passwordEncoder) {

        this.organizerRepository = organizerRepository;
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Organizer createOrganizer(
            String name,
            String email,
            String password,
            String organizationName) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name is required");
        }

        if (email == null || email.isBlank()) {
            throw new IllegalArgumentException("Email is required");
        }

        if (password == null || password.length() < 8) {
            throw new IllegalArgumentException(
                    "Password must contain at least 8 characters");
        }

        if (userRepository.existsByEmail(email.trim())) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        Organizer organizer = new Organizer();

        organizer.setName(name.trim());
        organizer.setEmail(email.trim().toLowerCase());
        organizer.setPassword(passwordEncoder.encode(password));
        organizer.setOrganizationName(organizationName);

        return organizerRepository.save(organizer);
    }
}
