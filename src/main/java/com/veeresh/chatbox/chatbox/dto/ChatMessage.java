package com.veeresh.chatbox.chatbox.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;

@Data
@RequiredArgsConstructor
@AllArgsConstructor
public class ChatMessage {

    private Long conversationId;
    private Long recipientId;
    private String content;

}