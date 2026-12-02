package com.veeresh.chatbox.chatbox.controller;

import com.veeresh.chatbox.chatbox.dto.ChatMessage;
import com.veeresh.chatbox.chatbox.dto.ChatMessageRequest;
import com.veeresh.chatbox.chatbox.dto.MessageDeliveryAck;
import com.veeresh.chatbox.chatbox.model.Conversation;
import com.veeresh.chatbox.chatbox.model.Message;
import com.veeresh.chatbox.chatbox.services.ChatService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/app/v1/chat")
public class ChatController {

    private final ChatService chatService;
    private final SimpMessagingTemplate simpMessagingTemplate;

    public ChatController(ChatService chatService, SimpMessagingTemplate simpMessagingTemplate) {
        this.chatService = chatService;
        this.simpMessagingTemplate = simpMessagingTemplate;
    }

    @PostMapping("/conversations")
    public ResponseEntity<?> createConversation(
            @RequestParam Long recipientUserId,
            Authentication authentication) {

        // Get logged-in user's ID from JWT
        Long currentUserId = Long.parseLong(authentication.getName());

        Conversation conversation =
                chatService.creatOrGetConversatoin(
                        currentUserId,
                        recipientUserId
                );

        return ResponseEntity.ok(
                Map.of(
                        "status", "success",
                        "message", "Conversation ready",
                        "conversationId", conversation.getId()
                )
        );
    }

    @PostMapping("/message")
    public ResponseEntity<?> sendMessage(@RequestBody ChatMessageRequest chatMessageRequest, Authentication authentication) {

        Long senderId = Long.parseLong(authentication.getName());

        Message message = chatService.sendMessage(chatMessageRequest.getConversationId(), senderId, chatMessageRequest.getContent());

        return ResponseEntity.status(HttpStatus.OK).body(Map.of(
                "status", "success",
                "message", "Message sent successfully",
                "messageId", message.getId(),
                "content", message.getContent(),
                "sentAt", message.getSentAt(),
                "messageStatus", message.getStatus()
        ));

    }


    @GetMapping("/messages/{conversationId}")
    public ResponseEntity<?> getMessages(
            @PathVariable Long conversationId,
            Authentication authentication) {

        Long currentUserId = Long.parseLong(authentication.getName());

        List<Message> messages = chatService.getMessages(
                conversationId,
                currentUserId
        );

        return ResponseEntity.ok(messages.stream()
                .map(message -> Map.of(
                        "messageId", message.getId(),
                        "senderId", message.getSender().getId(),
                        "content", message.getContent(),
                        "sentAt", message.getSentAt(),
                        "messageStatus", message.getStatus().toString()
                ))
                .collect(Collectors.toList()));
    }

    @MessageMapping("/private-message")
    public void sendPrivateMessage(ChatMessage chatMessage, Principal principal) {
        System.out.println("===== WEBSOCKET MESSAGE RECEIVED =====");


        // 1. Get sender ID from authenticated WebSocket session
        Long senderId = Long.parseLong(principal.getName());

        // 2. Validate recipient belongs to this conversation
        chatService.validateRecipient(
                chatMessage.getConversationId(),
                senderId,
                chatMessage.getRecipientId()
        );

        // 3. Save message in MySQL
        Message savedMessage = chatService.sendMessage(
                chatMessage.getConversationId(),
                senderId,
                chatMessage.getContent()
        );

        //. prepare response for recipient
        Map<String, Object> response=Map.of(
                "messageId",savedMessage.getId(),
                "conversationId", savedMessage.getConversation().getId(),
                "senderId", senderId,
                "content", savedMessage.getContent(),
                "sendAt", savedMessage.getSentAt(),
                "messageStatus", savedMessage.getStatus()
        );

        //4. deliver message only to the recipient
        simpMessagingTemplate.convertAndSendToUser(
                chatMessage.getRecipientId().toString(),
                "/queue/messages",
                response
        );
    }

    @MessageMapping("/message-delivered")
    public void markMsgDeliverd(MessageDeliveryAck messageDeliveryAck, Principal principal){
        System.out.println("marking as deliverd");
        Long recipientId= Long.valueOf(principal.getName());

        chatService.markDelivered(messageDeliveryAck.getMessageId(),recipientId);

    }
}
