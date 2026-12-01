
package com.eventify.eventify.config;

import com.eventify.eventify.service.OrganizerService;
import com.eventify.eventify.repository.UserRepository;

import org.springframework.boot.CommandLineRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

@Component
@ConditionalOnProperty(
        name = "eventify.bootstrap-organizer.enabled",
        havingValue = "true"
)
public class OrganizerAccountInitializer implements CommandLineRunner {

    private final OrganizerService organizerService;
    private final UserRepository userRepository;
    private final Environment environment;

    public OrganizerAccountInitializer(
            OrganizerService organizerService,
            UserRepository userRepository,
            Environment environment) {

        this.organizerService = organizerService;
        this.userRepository = userRepository;
        this.environment = environment;
    }

    @Override
    public void run(String... args) {

        String name = environment.getRequiredProperty(
                "eventify.bootstrap-organizer.name");

        String email = environment.getRequiredProperty(
                "eventify.bootstrap-organizer.email");

        String password = environment.getRequiredProperty(
                "eventify.bootstrap-organizer.password");

        String organizationName = environment.getRequiredProperty(
                "eventify.bootstrap-organizer.organization");

        if (userRepository.existsByEmail(email.trim())) {
            System.out.println("Organizer account already exists.");
            return;
        }

        organizerService.createOrganizer(
                name,
                email,
                password,
                organizationName
        );

        System.out.println("Initial Organizer account created.");
    }
}
