package com.nyayavoice.nyayavoice.service;

import com.nyayavoice.nyayavoice.model.User;
import com.nyayavoice.nyayavoice.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

@Service
public class UserService {

    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    // REGISTER
    public String register(User user) {

        if (user.getEmail() == null || user.getEmail().isEmpty()) {
            throw new RuntimeException("Email cannot be null");
        }

        if (user.getPassword() == null || user.getPassword().isEmpty()) {
            throw new RuntimeException("Password cannot be null");
        }

        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser.isPresent()) {
            throw new RuntimeException("User already exists");
        }

        user.setId(UUID.randomUUID().toString());
        userRepository.save(user);

        return user.getId();
    }

    // LOGIN
    public String login(User user) {

        if (user.getEmail() == null || user.getPassword() == null) {
            throw new RuntimeException("Invalid input");
        }

        Optional<User> existingUser = userRepository.findByEmail(user.getEmail());

        if (existingUser.isEmpty()) {
            throw new RuntimeException("User not found");
        }

        if (!existingUser.get().getPassword().equals(user.getPassword())) {
            throw new RuntimeException("Invalid password");
        }

        return existingUser.get().getId();
    }
}