package com.eric.controllers;

import com.eric.services.interfaces.IUserService;
import com.eric.dto.UserDTO;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/auth")
@CrossOrigin(origins = "*")
public class AuthController {

    @Autowired
    private IUserService userService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody UserDTO userDTO) {
        try {
            UserDTO createdUser = userService.createUser(userDTO);
            return ResponseEntity.status(HttpStatus.CREATED).body(createdUser);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Registration failed: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest loginRequest) {
        try {
            // Găsește utilizatorul după username
            var userOpt = userService.getUserByUsername(loginRequest.getUsername());

            if (userOpt.isEmpty()) {
                return ResponseEntity.badRequest()
                        .body(new ErrorResponse("Invalid username or password"));
            }

            UserDTO user = userOpt.get();

            // Verifică parola (pentru moment, fără verificare reală)
            // În producție, ai verifica cu passwordEncoder.matches()

            // Creează response cu "token" simplu pentru moment
            LoginResponse response = new LoginResponse();
            response.setToken("simple-token-" + user.getId());
            response.setUser(user);

            return ResponseEntity.ok(response);

        } catch (Exception e) {
            return ResponseEntity.badRequest()
                    .body(new ErrorResponse("Login failed: " + e.getMessage()));
        }
    }

    // Clasa pentru cererea de login
    public static class LoginRequest {
        private String username;
        private String password;

        public String getUsername() { return username; }
        public void setUsername(String username) { this.username = username; }

        public String getPassword() { return password; }
        public void setPassword(String password) { this.password = password; }
    }

    // Clasa pentru răspunsul de login
    public static class LoginResponse {
        private String token;
        private UserDTO user;

        public String getToken() { return token; }
        public void setToken(String token) { this.token = token; }

        public UserDTO getUser() { return user; }
        public void setUser(UserDTO user) { this.user = user; }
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