package com.apothecary.user.controller;

import com.apothecary.user.dto.AuthResponse;
import com.apothecary.user.dto.LoginRequest;
import com.apothecary.user.dto.RegisterRequest;
import com.apothecary.user.dto.UserDTO;
import com.apothecary.user.service.UserService;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired
    private UserService userService;

    @GetMapping("/register")
    public ResponseEntity<java.util.Map<String, String>> registerHelp() {
        java.util.Map<String, String> help = new java.util.HashMap<>();
        help.put("message", "Please use HTTP POST (not GET) for registration.");
        help.put("method", "POST");
        help.put("sampleBody", "{\"name\":\"Jane Doe\",\"email\":\"jane@example.com\",\"password\":\"Password@123\",\"phone\":\"+1-800-555-0123\"}");
        return ResponseEntity.ok(help);
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthResponse response = userService.register(request);
        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/login")
    public ResponseEntity<java.util.Map<String, String>> loginHelp() {
        java.util.Map<String, String> help = new java.util.HashMap<>();
        help.put("message", "Please use HTTP POST (not GET) for login.");
        help.put("method", "POST");
        help.put("sampleBody", "{\"email\":\"admin@apothecary.com\",\"password\":\"Admin@123\"}");
        return ResponseEntity.ok(help);
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthResponse response = userService.login(request);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/profile")
    public ResponseEntity<UserDTO> getProfile(Authentication authentication) {
        String email = authentication.getName();
        UserDTO user = userService.getUserByEmail(email);
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable("id") Long id, jakarta.servlet.http.HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String currentRole = (String) httpRequest.getAttribute("authenticatedUserRole");
        UserDTO user = userService.getUserById(id, currentUserId, currentRole);
        return ResponseEntity.ok(user);
    }

    @PutMapping("/{id}")
    public ResponseEntity<UserDTO> updateUser(
            @PathVariable("id") Long id,
            @Valid @RequestBody com.apothecary.user.dto.UpdateProfileRequest request,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String currentRole = (String) httpRequest.getAttribute("authenticatedUserRole");
        UserDTO updated = userService.updateUser(id, request, currentUserId, currentRole);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<java.util.Map<String, String>> deleteUser(
            @PathVariable("id") Long id,
            jakarta.servlet.http.HttpServletRequest httpRequest) {
        Long currentUserId = (Long) httpRequest.getAttribute("authenticatedUserId");
        String currentRole = (String) httpRequest.getAttribute("authenticatedUserRole");
        userService.deleteUser(id, currentUserId, currentRole);
        java.util.Map<String, String> response = new java.util.HashMap<>();
        response.put("message", "User with ID " + id + " has been successfully deleted.");
        return ResponseEntity.ok(response);
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<UserDTO>> getAllUsers() {
        List<UserDTO> users = userService.getAllUsers();
        return ResponseEntity.ok(users);
    }
}
