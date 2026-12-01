
package com.eventify.eventify.service;

import com.eventify.eventify.entity.Organizer;
import com.eventify.eventify.entity.Participant;
import com.eventify.eventify.entity.User;
import com.eventify.eventify.repository.UserRepository;

import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class CustomUserDetailsService implements UserDetailsService {

    private final UserRepository userRepository;

    public CustomUserDetailsService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @Override
    public UserDetails loadUserByUsername(String email)
            throws UsernameNotFoundException {

        User user = userRepository.findByEmail(email)
                .orElseThrow(() ->
                        new UsernameNotFoundException(
                                "Account not found: " + email
                        )
                );

        String role;

        if (user instanceof Organizer) {
            role = "ROLE_ORGANIZER";
        } else if (user instanceof Participant) {
            role = "ROLE_PARTICIPANT";
        } else {
            throw new UsernameNotFoundException(
                    "User role is not recognized"
            );
        }

        return new org.springframework.security.core.userdetails.User(
                user.getEmail(),
                user.getPassword(),
                List.of(new SimpleGrantedAuthority(role))
        );
    }
}
