package se.yrgo.userservice.service;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import se.yrgo.userservice.dto.RegisterRequest;
import se.yrgo.userservice.dto.UpdateUserRequest;
import se.yrgo.userservice.dto.UserResponse;
import se.yrgo.userservice.exception.UserNotFoundException;
import se.yrgo.userservice.exception.UsernameTakenException;
import se.yrgo.userservice.model.Role;
import se.yrgo.userservice.model.User;
import se.yrgo.userservice.repository.RoleRepository;
import se.yrgo.userservice.repository.UserRepository;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class UserService {
    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository u, RoleRepository r, PasswordEncoder p) {
        this.userRepository = u; this.roleRepository = r; this.passwordEncoder = p;
    }

    public UserResponse register(RegisterRequest req) {
        if (userRepository.existsByUsername(req.username()))
            throw new UsernameTakenException(req.username());

        User user = new User(req.username(), req.email(),
                passwordEncoder.encode(req.password()));
        roleRepository.findByName("ROLE_USER").ifPresent(r -> user.getRoles().add(r));
        return toResponse(userRepository.save(user));
    }

    public UserResponse getById(Long id) {
        return toResponse(userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id)));
    }

    public List<UserResponse> getAll() {
        return userRepository.findAll().stream().map(this::toResponse).toList();
    }

    public UserResponse update(Long id, UpdateUserRequest req) {
        User user = userRepository.findById(id)
                .orElseThrow(() -> new UserNotFoundException(id));
        if (req.email() != null) user.setEmail(req.email());
        if (req.password() != null) user.setPasswordHash(passwordEncoder.encode(req.password()));
        return toResponse(userRepository.save(user));
    }

    public void delete(Long id) {
        if (!userRepository.existsById(id)) throw new UserNotFoundException(id);
        userRepository.deleteById(id);
    }

    private UserResponse toResponse(User u) {
        return new UserResponse(u.getId(), u.getUsername(), u.getEmail(),
                u.getRoles().stream().map(Role::getName).collect(Collectors.toSet()));
    }
}