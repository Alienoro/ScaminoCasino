package se.yrgo.userservice.config;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import se.yrgo.userservice.model.Role;
import se.yrgo.userservice.repository.RoleRepository;

import java.util.List;
@Component
public class DataInitializer implements CommandLineRunner {
    private final RoleRepository roles;
    public DataInitializer(RoleRepository roles) { this.roles = roles; }

    @Override
    public void run(String... args) {
        for (String name : List.of("ROLE_USER", "ROLE_ADMIN"))
            if (roles.findByName(name).isEmpty()) roles.save(new Role(name));
    }
}