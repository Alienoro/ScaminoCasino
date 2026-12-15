package se.yrgo.userservice.controller;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import se.yrgo.userservice.dto.UpdateUserRequest;
import se.yrgo.userservice.dto.UserResponse;
import se.yrgo.userservice.service.UserService;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {
    private final UserService service;
    public UserController(UserService s) { this.service = s; }

    @GetMapping            public List<UserResponse> all() { return service.getAll(); }
    @GetMapping("/{id}")   public UserResponse one(@PathVariable Long id) { return service.getById(id); }
    @PutMapping("/{id}")   public UserResponse update(@PathVariable Long id,
                                                      @Valid @RequestBody UpdateUserRequest req) { return service.update(id, req); }
    @DeleteMapping("/{id}") @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) { service.delete(id); }
}