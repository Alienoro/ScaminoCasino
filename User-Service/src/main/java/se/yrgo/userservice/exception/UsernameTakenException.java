package se.yrgo.userservice.exception;

public class UsernameTakenException extends RuntimeException {
    public UsernameTakenException(String name) { super("Username taken: " + name); }
}