package com.raj.my_first_api;

public class ReadReceiptEvent {
    private Long messageId;
    private User reader;
    private User peer;

    public Long getMessageId() {
        return messageId;
    }

    public void setMessageId(Long messageId) {
        this.messageId = messageId;
    }

    public User getReader() {
        return reader;
    }

    public void setReader(User reader) {
        this.reader = reader;
    }

    public User getPeer() {
        return peer;
    }

    public void setPeer(User peer) {
        this.peer = peer;
    }

    public Long getPeerId() {
        if (peer == null) {
            return null;
        }
        return peer.getId();
    }
}
