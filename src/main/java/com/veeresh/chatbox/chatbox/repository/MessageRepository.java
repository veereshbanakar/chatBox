package com.veeresh.chatbox.chatbox.repository;

import com.veeresh.chatbox.chatbox.enums.MessageStatus;
import com.veeresh.chatbox.chatbox.model.Message;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface MessageRepository extends JpaRepository<Message, Long> {

    List<Message> findByConversationIdOrderBySentAtAsc(Long conversationId);

    List<Message> findByConversationIdAndStatus(Long conversationId, MessageStatus status
    );
}