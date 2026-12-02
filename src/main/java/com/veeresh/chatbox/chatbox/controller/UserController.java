package com.veeresh.chatbox.chatbox.controller;

import com.veeresh.chatbox.chatbox.dto.UserResponse;
import com.veeresh.chatbox.chatbox.dto.UserSearchResponse;
import com.veeresh.chatbox.chatbox.services.UserService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/app/v1/user")
public class UserController {

    private final UserService userService;


    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/profile")
    public ResponseEntity<?> getUserById(Authentication authentication){
        String userId=authentication.getName();
        UserResponse response=userService.getUserProfile(userId);

        return ResponseEntity.status(HttpStatus.OK).body(Map.of("msg","User profile available","data",response,"status","success"));
    }

    @GetMapping("/search")
    public ResponseEntity<?> getUserByMobileNumber(
            @RequestParam String mobileNumber,
            Authentication authentication) {

        UserSearchResponse userSearchResponse =
                userService.findUserByMobileNumber(
                        mobileNumber,
                        authentication.getName()
                );

        if (userSearchResponse == null) {
            return ResponseEntity.status(HttpStatus.NOT_FOUND)
                    .body(Map.of("msg", "User not found", "data", List.of(), "status", "fail"));
        }

        return ResponseEntity.ok(
                Map.of("msg", "User found", "data", userSearchResponse, "status", "success")
        );
    }

}

