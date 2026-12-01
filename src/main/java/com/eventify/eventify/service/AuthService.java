package com.eventify.eventify.service;

import com.eventify.eventify.entity.Participant;
import com.eventify.eventify.repository.ParticipantRepository;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class AuthService {

    private final ParticipantRepository participantRepository;
    private final PasswordEncoder passwordEncoder;

    public AuthService(
            ParticipantRepository participantRepository,
            PasswordEncoder passwordEncoder) {

        this.participantRepository = participantRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Transactional
    public Participant registerParticipant(
            String name,
            String email,
            String password,
            String phoneNumber) {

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

        if (participantRepository.existsByEmail(email.trim())) {
            throw new IllegalArgumentException(
                    "Email is already registered");
        }

        Participant participant = new Participant();

        participant.setName(name.trim());
        participant.setEmail(email.trim().toLowerCase());
        participant.setPassword(passwordEncoder.encode(password));
        participant.setPhoneNumber(phoneNumber);

        return participantRepository.save(participant);
    }
}