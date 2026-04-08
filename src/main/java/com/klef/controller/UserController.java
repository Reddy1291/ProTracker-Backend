package com.klef.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import com.klef.service.UserService;
import com.klef.model.User;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService service;

    // TEST API
    @GetMapping("/test")
    public String test() {
        return "Backend is working and connected to MySQL!";
    }

    // GET ALL USERS
    @GetMapping
    public List<User> getUsers() {
        return service.getAllUsers();
    }

    // GET USER BY ID
    @GetMapping("/{id}")
    public ResponseEntity<User> getUserById(@PathVariable Long id) {
        return service.getUserById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // LOGIN
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials) {
        String email = credentials.get("email");
        String password = credentials.get("password");
        User user = service.login(email, password);
        if (user != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", user);
            return ResponseEntity.ok(response);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Invalid email or password");
        return ResponseEntity.status(401).body(response);
    }

    // SIGNUP
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody User user) {
        User created = service.signup(user);
        if (created != null) {
            Map<String, Object> response = new HashMap<>();
            response.put("success", true);
            response.put("user", created);
            return ResponseEntity.ok(response);
        }
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", "Email already exists");
        return ResponseEntity.status(409).body(response);
    }

    // FORGOT PASSWORD - Check if email exists
    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        Map<String, Object> response = new HashMap<>();
        if (email == null || email.isEmpty()) {
            response.put("success", false);
            response.put("message", "Email is required");
            return ResponseEntity.badRequest().body(response);
        }
        boolean exists = service.existsByEmail(email);
        if (exists) {
            response.put("success", true);
            response.put("message", "Email verified. You can now reset your password.");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "No account found with this email address.");
        return ResponseEntity.status(404).body(response);
    }

    // RESET PASSWORD
    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@RequestBody Map<String, String> request) {
        String email = request.get("email");
        String newPassword = request.get("newPassword");
        Map<String, Object> response = new HashMap<>();
        if (email == null || newPassword == null || newPassword.length() < 8) {
            response.put("success", false);
            response.put("message", "Email and a password with at least 8 characters are required.");
            return ResponseEntity.badRequest().body(response);
        }
        boolean updated = service.resetPassword(email, newPassword);
        if (updated) {
            response.put("success", true);
            response.put("message", "Password has been reset successfully.");
            return ResponseEntity.ok(response);
        }
        response.put("success", false);
        response.put("message", "No account found with this email address.");
        return ResponseEntity.status(404).body(response);
    }

    // UPDATE USER PROFILE
    @PutMapping("/{id}")
    public ResponseEntity<User> updateUser(@PathVariable Long id, @RequestBody User user) {
        User updated = service.updateUser(id, user);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        }
        return ResponseEntity.notFound().build();
    }

    // DELETE USER
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable Long id) {
        service.deleteUser(id);
        return ResponseEntity.ok().build();
    }
}