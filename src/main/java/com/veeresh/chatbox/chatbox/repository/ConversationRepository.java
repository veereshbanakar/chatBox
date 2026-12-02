package com.veeresh.chatbox.chatbox.repository;

import com.veeresh.chatbox.chatbox.model.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ConversationRepository extends JpaRepository<Conversation,Long> {

    @Query("""
        SELECT c FROM Conversation c
        WHERE (c.userOne.id = :userOneId AND c.userTwo.id = :userTwoId)
           OR (c.userOne.id = :userTwoId AND c.userTwo.id = :userOneId)
    """)
    Optional<Conversation> findConversationBetweenUsers(
            @Param("userOneId") Long userOneId,
            @Param("userTwoId") Long userTwoId
    );

}
