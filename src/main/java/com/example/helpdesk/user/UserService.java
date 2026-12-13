package com.example.helpdesk.user;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    public UserService(UserRepository userRepository, PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User createUser(String username, String email, String rawPassword) {
        if (userRepository.existsByUsername(username)) {
            throw new UsernameAlreadyExistsException(username);
        }
        User user = new User();
        user.setUsername(username);
        user.setEmail(email);
        // BCrypt sam generuje losowa sol i zapisuje ja w wyniku ($2a$10$<sol><hash>).
        user.setPassword(passwordEncoder.encode(rawPassword));
        // Kazdy nowy uzytkownik dostaje role USER; ADMIN nadajemy recznie (np. w bazie).
        user.setRole(Role.USER);
        return userRepository.save(user);
    }

    public List<User> getAllUsers() {
        return userRepository.findAll();
    }

    public Optional<User> getUserById(Long id) {
        return userRepository.findById(id);
    }

    public Optional<User> updateUser(Long id, String username, String email) {

        Optional<User> user = userRepository.findById(id);

        if (user.isPresent()) {
            User updateUser = user.get();
            updateUser.setUsername(username);
            updateUser.setEmail(email);
            return Optional.of(userRepository.save(updateUser));
        } else {
            return Optional.empty();


        }
    }

    public boolean deleteUser(Long id) {
        if (userRepository.existsById(id)) {
            userRepository.deleteById(id);
            return true;
        } else {
            return false;
        }

    }
}
