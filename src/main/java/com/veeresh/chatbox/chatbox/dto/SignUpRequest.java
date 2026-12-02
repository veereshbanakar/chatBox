package com.veeresh.chatbox.chatbox.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
public class SignUpRequest {

    @NotBlank(message = "Name is required")
    private String name;

    @Email(message="Enter a valid email")
    @NotBlank(message = "Email is required field")
    private String email;

    @NotBlank(message = "Mobile number is required")
    @Pattern(
            regexp = "^\\+[1-9]\\d{7,14}$",
            message = "Enter a valid mobile number with country code"
    )
    private String mobileNumber;

    @NotBlank(message = "Password is required")
    @Size(min = 8, message = "Password must contain at least 8 characters")
    private String password;

}
