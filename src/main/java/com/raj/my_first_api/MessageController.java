package com.raj.my_first_api;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/messages")
@CrossOrigin(origins = "*")
public class MessageController {

    @Autowired
    private MessageRepository messageRepository;
    @Autowired
    private UserRepository userRepository;

    @PostMapping
    public ResponseEntity<MessageResponse> saveMessage(@RequestBody CreateMessageRequest request) {
        Message normalizedMessage = normalizeMessage(request);
        if (normalizedMessage == null) {
            return ResponseEntity.badRequest().build();
        }
        Message savedMessage = messageRepository.save(normalizedMessage);
        return ResponseEntity.status(HttpStatus.CREATED).body(MessageResponse.from(savedMessage));
    }

    @GetMapping("/inbox/{userId}")
    public Page<MessageResponse> getInbox(
            @PathVariable Long userId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size
    ) {
        Pageable paging = PageRequest.of(page, size, Sort.by("timestamp").descending());
        return messageRepository.findByReceiver_Id(userId, paging).map(MessageResponse::from);
    }

    @GetMapping("/{user1}/{user2}")
    public ResponseEntity<List<MessageResponse>> getChatHistory(@PathVariable Long user1, @PathVariable Long user2) {
        if (!userRepository.existsById(user1) || !userRepository.existsById(user2)) {
            return ResponseEntity.notFound().build();
        }

        List<MessageResponse> history = messageRepository.findChatHistory(user1, user2)
                .stream()
                .map(MessageResponse::from)
                .toList();
        return ResponseEntity.ok(history);
    }

    private Message normalizeMessage(CreateMessageRequest request) {
        if (request == null || request.getContent() == null || request.getContent().trim().isEmpty()) {
            return null;
        }

        Long senderId = resolveUserId(request.getSenderId(), request.getSender());
        Long receiverId = resolveUserId(request.getReceiverId(), request.getReceiver());
        if (senderId == null || receiverId == null) {
            return null;
        }

        User sender = userRepository.findById(senderId).orElse(null);
        User receiver = userRepository.findById(receiverId).orElse(null);
        if (sender == null || receiver == null) {
            return null;
        }

        Message message = new Message();
        message.setContent(request.getContent().trim());
        message.setSender(sender);
        message.setReceiver(receiver);
        return message;
    }

    private Long resolveUserId(Long directId, User nestedUser) {
        if (directId != null) {
            return directId;
        }
        return nestedUser == null ? null : nestedUser.getId();
    }
}
