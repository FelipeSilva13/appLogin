package com.appLogin.appLogin.service;

import java.util.Locale;
import java.util.Optional;
import java.util.regex.Pattern;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import com.appLogin.appLogin.model.User;
import com.appLogin.appLogin.repository.UserRepository;

@Service
public class UserService {
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");

    private final UserRepository repository;
    private final BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();

    public UserService(UserRepository repository) {
        this.repository = repository;
    }

    public boolean register(String email, String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        if (!isValidEmail(normalizedEmail) || rawPassword == null || rawPassword.length() < 8) {
            return false;
        }
        if (repository.existsByEmail(normalizedEmail)) {
            return false;
        }
        User user = new User();
        user.setEmail(normalizedEmail);
        user.setPassword(encoder.encode(rawPassword));
        repository.save(user);
        return true;
    }

    public Optional<User> authenticate(String email, String rawPassword) {
        String normalizedEmail = normalizeEmail(email);
        if (!isValidEmail(normalizedEmail) || !StringUtils.hasText(rawPassword)) {
            return Optional.empty();
        }
        Optional<User> user = repository.findByEmail(normalizedEmail);
        if (user.isPresent() && encoder.matches(rawPassword, user.get().getPassword())) {
            return user;
        }
        return Optional.empty();
    }

    private String normalizeEmail(String email) {
        if (!StringUtils.hasText(email)) {
            return "";
        }
        return email.trim().toLowerCase(Locale.ROOT);
    }

    public boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(normalizeEmail(email)).matches();
    }
}
