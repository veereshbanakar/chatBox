package com.veeresh.chatbox.chatbox.controller;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/app/v1/test")
public class TestController {

    @GetMapping("/profile")
    public Map<String, Object> getProfile(Authentication authentication) {

        String userId = authentication.getName();

        return Map.of(
                "message", "JWT authentication successful",
                "userId", userId
        );
    }
}