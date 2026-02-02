package com.im.server.repository;

import com.im.server.entity.Message;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * 消息数据访问层
 */
@Repository
public interface MessageRepository extends JpaRepository<Message, Long> {

    /**
     * 根据会话 ID 查询消息（分页）
     */
    Page<Message> findByConversationIdOrderByCreatedAtDesc(String conversationId, Pageable pageable);

    /**
     * 根据会话 ID 查询最新消息
     */
    List<Message> findTop20ByConversationIdOrderByCreatedAtDesc(String conversationId);
}
