package com.veeresh.chatbox.chatbox.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class UserSearchResponse {
    private Long userId;
    private String name;
    private String mobileNumber;
}
