package com.eric.controllers;

import com.eric.services.interfaces.IUserService;
import com.eric.dto.UserDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/users")
public class UserController {

    @Autowired
    private IUserService userService;

    @PostMapping("/register")
    public ResponseEntity<?> registerUser(@Valid @RequestBody UserDTO userDTO) {
        System.out.println("🔵 [UserController] Register request received!");
        System.out.println("🔵 Username: " + userDTO.getUsername());
        System.out.println("🔵 Email: " + userDTO.getEmail());

        try {
            UserDTO createdUser = userService.createUser(userDTO);
            System.out.println("✅ [UserController] User created successfully: " + createdUser.getUsername());
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (RuntimeException e) {
            System.err.println("❌ [UserController] Registration failed: " + e.getMessage());
            e.printStackTrace();
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Registration failed: " + e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    public ResponseEntity<UserDTO> getUserById(@PathVariable Long id) {
        System.out.println("🔵 [UserController] Get user by ID: " + id);
        Optional<UserDTO> user = userService.getUserById(id);
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/username/{username}")
    public ResponseEntity<UserDTO> getUserByUsername(@PathVariable String username) {
        System.out.println("🔵 [UserController] Get user by username: " + username);
        Optional<UserDTO> user = userService.getUserByUsername(username);
        return user.map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/search")
    public ResponseEntity<List<UserDTO>> searchUsers(@RequestParam String query) {
        System.out.println("🔵 [UserController] Search users: " + query);
        List<UserDTO> users = userService.searchUsers(query);
        return ResponseEntity.ok(users);
    }

    @GetMapping("/online")
    public ResponseEntity<List<UserDTO>> getOnlineUsers() {
        System.out.println("🔵 [UserController] Get online users");
        List<UserDTO> users = userService.getOnlineUsers();
        return ResponseEntity.ok(users);
    }

    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable Long id, @Valid @RequestBody UserDTO userDTO) {
        System.out.println("🔵 [UserController] Update user: " + id);
        try {
            UserDTO updatedUser = userService.updateUser(id, userDTO);
            return ResponseEntity.ok(updatedUser);
        } catch (RuntimeException e) {
            System.err.println("❌ [UserController] Update failed: " + e.getMessage());
            return ResponseEntity.notFound().build();
        }
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteUser(@PathVariable Long id) {
        System.out.println("🔵 [UserController] Delete user: " + id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/online")
    public ResponseEntity<Void> setOnlineStatus(@PathVariable Long id, @RequestParam boolean isOnline) {
        System.out.println("🔵 [UserController] Set online status: " + id + " -> " + isOnline);
        userService.setUserOnlineStatus(id, isOnline);
        return ResponseEntity.ok().build();
    }

    @GetMapping("/exists/username/{username}")
    public ResponseEntity<Boolean> existsByUsername(@PathVariable String username) {
        System.out.println("🔵 [UserController] Check username exists: " + username);
        boolean exists = userService.existsByUsername(username);
        return ResponseEntity.ok(exists);
    }

    @GetMapping("/exists/email/{email}")
    public ResponseEntity<Boolean> existsByEmail(@PathVariable String email) {
        System.out.println("🔵 [UserController] Check email exists: " + email);
        boolean exists = userService.existsByEmail(email);
        return ResponseEntity.ok(exists);
    }

    // Test endpoint pentru debugging
    @GetMapping("/test")
    public ResponseEntity<String> testEndpoint() {
        System.out.println("🟢 [UserController] Test endpoint hit!");
        return ResponseEntity.ok("UserController is working! 🚀");
    }

    // Clasa pentru erori
    public static class ErrorResponse {
        private String message;

        public ErrorResponse(String message) {
            this.message = message;
        }

        public String getMessage() { return message; }
        public void setMessage(String message) { this.message = message; }
    }
}