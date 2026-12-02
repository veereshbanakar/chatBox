package com.veeresh.chatbox.chatbox.dto;

import lombok.AllArgsConstructor;
import lombok.Data;

@Data
@AllArgsConstructor
public class ChatMessageRequest {
    private Long conversationId;
    private String content;
}
