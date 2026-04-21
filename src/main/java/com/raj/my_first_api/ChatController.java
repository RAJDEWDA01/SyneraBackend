package com.raj.my_first_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Controller;

@Controller
public class ChatController {
    @Autowired
    private SimpMessagingTemplate messagingTemplate;
    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private UserRepository userRepository;

    @MessageMapping("/chat")
    public void processMessage(@Payload Message chatMessage) {
        chatMessage.setSender(requireUser(chatMessage.getSender(), "sender"));
        chatMessage.setReceiver(requireUser(chatMessage.getReceiver(), "receiver"));
        Message savedMessage = messageRepository.save(chatMessage);

        messagingTemplate.convertAndSend(
                "/queue/messages/user/" + savedMessage.getReceiver().getId(),
                MessageResponse.from(savedMessage)
        );
    }
    @MessageMapping("/typing")
    public void processTyping(@Payload TypingEvent event) {
        // We do NOT save this to the database!
        // We just bounce it directly to the receiver's private typing queue.
        if (event.getReceiverId() == null) {
            throw new IllegalArgumentException("Typing event receiver is required.");
        }
        messagingTemplate.convertAndSend(
                "/queue/typing/user/" + event.getReceiverId(),
                event
        );
    }

    @MessageMapping("/read-receipt")
    public void processReadReceipt(@Payload ReadReceiptEvent event) {
        if (event.getPeerId() == null) {
            throw new IllegalArgumentException("Read receipt peer is required.");
        }
        messagingTemplate.convertAndSend(
                "/queue/read-receipts/user/" + event.getPeerId(),
                event
        );
    }

    private User requireUser(User userRef, String label) {
        if (userRef == null || userRef.getId() == null) {
            throw new IllegalArgumentException("Message " + label + " id is required.");
        }
        return userRepository.findById(userRef.getId())
                .orElseThrow(() -> new IllegalArgumentException("Unknown " + label + " id: " + userRef.getId()));
    }
}
