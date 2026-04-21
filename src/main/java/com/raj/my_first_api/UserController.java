package com.raj.my_first_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.regex.Pattern;

@RestController
@RequestMapping("/api/users")
@CrossOrigin(origins = "*")
public class UserController {

    private static final Pattern USERNAME_PATTERN = Pattern.compile("[A-Za-z0-9_]{3,24}");

    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<UserResponse> registerUser(
            @RequestParam(required = false) String username,
            @RequestBody(required = false) CreateUserRequest request
    ) {
        String rawUsername = username != null ? username : request != null ? request.getUsername() : null;
        User existingUser = findExistingValidUser(rawUsername);
        if (existingUser != null) {
            return ResponseEntity.ok(UserResponse.from(existingUser));
        }

        User newUser = createUser(rawUsername, request);
        if (newUser == null) {
            return ResponseEntity.badRequest().build();
        }
        try {
            return ResponseEntity.status(HttpStatus.CREATED).body(UserResponse.from(userRepository.save(newUser)));
        } catch (DataIntegrityViolationException exception) {
            return ResponseEntity.status(HttpStatus.CONFLICT).build();
        }
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponse> registerUserByUsername(@RequestParam String username) {
        return registerUser(username, null);
    }

    @PostMapping("/signup")
    public ResponseEntity<UserResponse> signupUserByUsername(@RequestParam String username) {
        return registerUser(username, null);
    }

    @PostMapping("/login")
    public ResponseEntity<UserResponse> login(@RequestParam String username) {
        String normalizedUsername = normalizeUsername(username);
        if (normalizedUsername == null) {
            return ResponseEntity.badRequest().build();
        }

        User user = userRepository.findByUsername(normalizedUsername);
        if (user == null) {
            return ResponseEntity.notFound().build();
        }
        return ResponseEntity.ok(UserResponse.from(user));
    }

    @GetMapping
    public List<UserResponse> getAllUsers() {
        return userRepository.findAll()
                .stream()
                .map(UserResponse::from)
                .toList();
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getUserById(@PathVariable Long id) {
        return userRepository.findById(id)
                .map(UserResponse::from)
                .map(ResponseEntity::ok)
                .orElseGet(() -> ResponseEntity.notFound().build());
    }

    private User findExistingValidUser(String rawUsername) {
        String username = normalizeUsername(rawUsername);
        if (username == null) {
            return null;
        }
        return userRepository.findByUsername(username);
    }

    private User createUser(String rawUsername, CreateUserRequest request) {
        String username = normalizeUsername(rawUsername);
        if (username == null) {
            return null;
        }

        User user = new User();
        user.setUsername(username);
        user.setEmail(firstNonBlank(
                request == null ? null : request.getEmail(),
                username + "@synera.local"
        ));
        user.setPassword(firstNonBlank(
                request == null ? null : request.getPassword(),
                "local-dev-password-" + username
        ));
        return user;
    }

    private String normalizeUsername(String rawUsername) {
        if (rawUsername == null) {
            return null;
        }
        String username = rawUsername.trim();
        if (!USERNAME_PATTERN.matcher(username).matches()) {
            return null;
        }
        return username;
    }

    private String firstNonBlank(String value, String fallback) {
        if (value == null || value.trim().isEmpty()) {
            return fallback;
        }
        return value.trim();
    }
}
