package com.raj.my_first_api;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface MessageRepository  extends JpaRepository<Message,Long> {
    // This fetches all messages where either you sent it to Amit, or Amit sent it to you, sorted by oldest to newest!
    @Query("SELECT m FROM Message m WHERE (m.sender.id = :user1 AND m.receiver.id = :user2) OR (m.sender.id = :user2 AND m.receiver.id = :user1) ORDER BY m.id ASC")
    List<Message> findChatHistory(@Param("user1") Long user1, @Param("user2") Long user2);
    //SELECT * FROM messages WHERE receiver_id = ?
    Page<Message> findByReceiver_Id(Long receiverId, Pageable pageable);
}
