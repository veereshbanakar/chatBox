package com.veeresh.chatbox.chatbox.services;

import com.veeresh.chatbox.chatbox.enums.MessageStatus;
import com.veeresh.chatbox.chatbox.model.Conversation;
import com.veeresh.chatbox.chatbox.model.Message;
import com.veeresh.chatbox.chatbox.model.User;
import com.veeresh.chatbox.chatbox.repository.ConversationRepository;
import com.veeresh.chatbox.chatbox.repository.MessageRepository;
import com.veeresh.chatbox.chatbox.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ChatService {

    private final ConversationRepository conversationRepository;
    private final UserRepository userRepository;
    private final MessageRepository messageRepository;


    public ChatService(ConversationRepository conversationRepository, UserRepository userRepository, MessageRepository messageRepository) {
        this.conversationRepository = conversationRepository;
        this.userRepository = userRepository;
        this.messageRepository = messageRepository;
    }

    public Conversation creatOrGetConversatoin(Long currentUserId, Long recipientsUserId){
        if(currentUserId.equals(recipientsUserId)){
            throw new RuntimeException("use cannot create conversation yourself");
        }

        User currentUser = userRepository.findById(currentUserId)
                .orElseThrow(() -> new RuntimeException("Current user not found"));

        User recipientUser = userRepository.findById(recipientsUserId)
                .orElseThrow(() -> new RuntimeException("Recipient user not found"));


        // Check for an existing conversation
        return conversationRepository
                .findConversationBetweenUsers(currentUserId, recipientsUserId)
                .orElseGet(() -> {

                    Conversation conversation = new Conversation();

                    // Store users in consistent ID order
                    if (currentUserId < recipientsUserId) {
                        conversation.setUserOne(currentUser);
                        conversation.setUserTwo(recipientUser);
                    } else {
                        conversation.setUserOne(recipientUser);
                        conversation.setUserTwo(currentUser);
                    }

                    return conversationRepository.save(conversation);
                });
    }


    public Message sendMessage(Long conversationId, Long senderId, String content){

        //1.find the conversation
        Conversation conversation=conversationRepository.findById(conversationId)
                .orElseThrow(()->new RuntimeException("conversation not exist"));

        boolean isParticipant=conversation.getUserOne().getId().equals(senderId) ||
                conversation.getUserTwo().getId().equals(senderId);

        if (!isParticipant) {
            throw new RuntimeException("You are not part of this conversation");
        }

        // 3. Validate message content
        if (content == null || content.trim().isEmpty()) {
            throw new RuntimeException("Message cannot be empty");
        }

        // 4. Create message
        Message message = new Message();
        message.setConversation(conversation);
        message.setSender(userRepository.findById(senderId)
                .orElseThrow(() -> new RuntimeException("Sender not found")));
        message.setContent(content.trim());

        // 5. Save message in database
        return messageRepository.save(message);

    }

    public List<Message> getMessages(Long conversationId, Long currentUserId) {

        // 1. Check whether conversation exists
        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        // 2. Verify current user is a participant
        boolean isParticipant =
                conversation.getUserOne().getId().equals(currentUserId) ||
                        conversation.getUserTwo().getId().equals(currentUserId);

        if (!isParticipant) {
            throw new RuntimeException("You are not part of this conversation");
        }

        // 3. Retrieve messages in chronological order
        return messageRepository.findByConversationIdOrderBySentAtAsc(conversationId);
    }

    public void validateRecipient(Long conversationId, Long senderId, Long recipientId) {

        Conversation conversation = conversationRepository.findById(conversationId)
                .orElseThrow(() -> new RuntimeException("Conversation not found"));

        boolean validParticipants =
                (conversation.getUserOne().getId().equals(senderId)
                        && conversation.getUserTwo().getId().equals(recipientId))
                        ||
                        (conversation.getUserTwo().getId().equals(senderId)
                                && conversation.getUserOne().getId().equals(recipientId));

        if (!validParticipants) {
            throw new RuntimeException("Invalid recipient for this conversation");
        }
    }

    @Transactional
    public void markDelivered(Long messageId, Long recipientId){

        Message message= messageRepository.findById(messageId)
                .orElseThrow(()->new  RuntimeException("message not found"));

        Conversation conversation=message.getConversation();
        boolean isRecipient= conversation.getUserOne().getId().equals(recipientId) || conversation.getUserTwo().getId().equals(recipientId);
        if(!isRecipient)
            throw new RuntimeException("you are not part of the conversation ");

        if(message.getSender().getId().equals(recipientId))
            throw new RuntimeException("sender not mark there own msg as delivered");

        if(message.getStatus()== MessageStatus.SENT) {
            message.setStatus(MessageStatus.DELIVERED);
            messageRepository.save(message);
        }

    }


}
