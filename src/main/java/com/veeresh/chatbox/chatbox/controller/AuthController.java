package com.veeresh.chatbox.chatbox.controller;

import com.veeresh.chatbox.chatbox.dto.LoginRequest;
import com.veeresh.chatbox.chatbox.dto.LoginResponse;
import com.veeresh.chatbox.chatbox.dto.SignUpRequest;
import com.veeresh.chatbox.chatbox.services.AuthService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/app/v1/auth")
@CrossOrigin(origins = "http://localhost:4200")
public class AuthController {

    private final AuthService authService;

    public AuthController(AuthService authService) {
        this.authService = authService;
    }

    @PostMapping("/signup")
    public ResponseEntity<?> registerUser(@Valid @RequestBody SignUpRequest request) {
        return authService.registerUser(request);
    }

    @PostMapping("/login")
    public ResponseEntity<?> loginUser(@Valid @RequestBody LoginRequest loginRequest) {
        LoginResponse response = authService.loginUser(loginRequest);

        return ResponseEntity.status(HttpStatus.OK).body(Map.of("msg", "Login successful", "data", response, "status", "success"));
    }
}
