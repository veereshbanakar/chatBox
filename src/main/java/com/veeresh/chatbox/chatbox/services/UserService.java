package com.veeresh.chatbox.chatbox.services;

import com.veeresh.chatbox.chatbox.dto.UserResponse;
import com.veeresh.chatbox.chatbox.dto.UserSearchResponse;
import com.veeresh.chatbox.chatbox.model.User;
import com.veeresh.chatbox.chatbox.repository.UserRepository;
import org.springframework.stereotype.Service;

import java.util.Optional;

@Service
public class UserService {

    private final UserRepository userRepository;


    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }


    public UserResponse getUserProfile(String userId) {

        User user = userRepository.findById(Long.valueOf(userId))
                .orElseThrow(() -> new RuntimeException("user not found"));

        return new UserResponse(user.getId(), user.getName(), user.getEmail(), user.getMobileNumber());

    }


    public UserSearchResponse findUserByMobileNumber(
            String mobileNumber, String currentUserId) {

        String normalizedNumber = mobileNumber.replaceAll("\\D", "");

        if (normalizedNumber.startsWith("91")
                && normalizedNumber.length() == 12) {
            normalizedNumber = normalizedNumber.substring(2);
        }

        if (normalizedNumber.length() != 10) {
            throw new IllegalArgumentException(
                    "Please enter a valid 10-digit mobile number");
        }

        Optional<User> optionalUser =
                userRepository.findByMobileNumber("+91" + normalizedNumber);

        if (optionalUser.isEmpty()) {
            return null;
        }

        User user = optionalUser.get();

        if (user.getId().toString().equals(currentUserId)) {
            throw new RuntimeException("You cannot search for yourself");
        }

        return new UserSearchResponse(
                user.getId(),
                user.getName(),
                user.getMobileNumber()
        );
    }
}
