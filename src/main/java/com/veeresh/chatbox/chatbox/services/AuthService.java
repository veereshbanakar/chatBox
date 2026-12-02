package com.veeresh.chatbox.chatbox.services;

import com.veeresh.chatbox.chatbox.dto.LoginRequest;
import com.veeresh.chatbox.chatbox.dto.LoginResponse;
import com.veeresh.chatbox.chatbox.dto.SignUpRequest;
import com.veeresh.chatbox.chatbox.model.User;
import com.veeresh.chatbox.chatbox.repository.UserRepository;
import com.veeresh.chatbox.chatbox.security.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Map;

@Service
public class AuthService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;

    public AuthService(UserRepository userRepository, PasswordEncoder passwordEncoder, JwtUtil jwtUtil) {
        this.userRepository = userRepository;
        this.passwordEncoder = passwordEncoder;
        this.jwtUtil = jwtUtil;
    }

    public ResponseEntity<?> registerUser(SignUpRequest request) {

        if (userRepository.existsByEmail(request.getEmail())) {
            return ResponseEntity.status(HttpStatus.FOUND).body(Map.of("msg","User already exist with this email","status","fail"));
        }

        if (userRepository.existsByMobileNumber(request.getMobileNumber())) {
            return ResponseEntity.status(HttpStatus.FOUND).body(Map.of("msg","User already exist with this Mobile Number","status","fail"));
        }

        User user = new User();
        user.setName(request.getName());
        user.setEmail(request.getEmail());
        user.setMobileNumber(request.getMobileNumber());

        user.setPassword(passwordEncoder.encode(request.getPassword()));

        userRepository.save(user);

        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of("msg","User Registered successfully","status","success"));
    }


    public LoginResponse loginUser(LoginRequest loginRequest){
        User user=userRepository.findByMobileNumber(loginRequest.getMobileNumber())
                .orElseThrow(()->new RuntimeException("invalid mobile number of password"));

        if(!passwordEncoder.matches(loginRequest.getPassword(),user.getPassword()))
            throw new RuntimeException("Mobile number or password not matching");

        String token= jwtUtil.generateToken(user.getId().toString());

        return new LoginResponse(token,user.getId(),user.getName(), user.getMobileNumber());
    }

}
