package com.raj.my_first_api; // Make sure this matches your package!

public class TypingEvent {
    private User sender;
    private User receiver;
    private Long senderId;
    private Long receiverId;
    private boolean typing; // true if they are typing, false if they stopped

    public User getSender() {
        return sender;
    }

    public void setSender(User sender) {
        this.sender = sender;
    }

    public User getReceiver() {
        return receiver;
    }

    public void setReceiver(User receiver) {
        this.receiver = receiver;
    }

    public Long getSenderId() {
        if (sender != null && sender.getId() != null) {
            return sender.getId();
        }
        return senderId;
    }

    public void setSenderId(Long senderId) {
        this.senderId = senderId;
    }

    public Long getReceiverId() {
        if (receiver != null && receiver.getId() != null) {
            return receiver.getId();
        }
        return receiverId;
    }

    public void setReceiverId(Long receiverId) {
        this.receiverId = receiverId;
    }

    public boolean isTyping() {
        return typing;
    }

    public void setTyping(boolean typing) {
        this.typing = typing;
    }
}
