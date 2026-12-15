package se.yrgo.userservice.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "users")
public class User {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String username;

    @Column(unique = true, nullable = false)
    private String email;

    @Column(nullable = false)
    private String passwordHash;

    private LocalDateTime createdAt = LocalDateTime.now();

    @ManyToMany(fetch = FetchType.EAGER)
    @JoinTable(name = "user_roles",
            joinColumns = @JoinColumn(name = "user_id"),
            inverseJoinColumns = @JoinColumn(name = "role_id"))
    private Set<Role> roles = new HashSet<>();

    protected User() {}

    public User(String username, String email, String passwordHash) {
        this.username = username;
        this.email = email;
        this.passwordHash = passwordHash;
    }

    public Long getId() {
        return id; }
    public String getUsername() {
        return username; }
    public String getEmail() {
        return email; }
    public String getPasswordHash() {
        return passwordHash; }
    public LocalDateTime getCreatedAt() {
        return createdAt; }
    public Set<Role> getRoles() {
        return roles; }

    public void setUsername(String username) {
        this.username = username; }
    public void setEmail(String email) {
        this.email = email; }
    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash; }
    public void setRoles(Set<Role> roles) {
        this.roles = roles; }
}