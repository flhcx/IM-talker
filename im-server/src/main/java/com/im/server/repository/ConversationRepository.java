package com.im.server.repository;

import com.im.server.entity.Conversation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 会话数据访问层
 */
@Repository
public interface ConversationRepository extends JpaRepository<Conversation, Long> {

    /**
     * 根据会话 ID 查找
     */
    Optional<Conversation> findByConversationId(String conversationId);

    /**
     * 查询用户的所有会话
     */
    @Query("SELECT c FROM Conversation c WHERE c.userId1 = :userId OR c.userId2 = :userId ORDER BY c.lastMessageTime DESC")
    List<Conversation> findByUserId(@Param("userId") Long userId);

    /**
     * 查找两个用户之间的私聊会话
     */
    @Query("SELECT c FROM Conversation c WHERE c.type = 1 AND ((c.userId1 = :userId1 AND c.userId2 = :userId2) OR (c.userId1 = :userId2 AND c.userId2 = :userId1))")
    Optional<Conversation> findPrivateConversation(@Param("userId1") Long userId1, @Param("userId2") Long userId2);
}
