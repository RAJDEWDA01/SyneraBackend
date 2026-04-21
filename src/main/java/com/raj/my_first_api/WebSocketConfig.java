package com.raj.my_first_api;

import org.springframework.context.annotation.Configuration;
import org.springframework.messaging.simp.config.MessageBrokerRegistry;
import org.springframework.web.socket.config.annotation.EnableWebSocketMessageBroker;
import org.springframework.web.socket.config.annotation.StompEndpointRegistry;
import org.springframework.web.socket.config.annotation.WebSocketMessageBrokerConfigurer;

@Configuration
@EnableWebSocketMessageBroker // Turns on the real-time switchboard!
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        // This is the URL your Android app will connect  to "open the phone line"
        // We use setAllowedOriginPatterns("*") so Postman and Android can connect without security blocks for now.
        registry.addEndpoint("/ws").setAllowedOriginPatterns("*").withSockJS();
    }

    @Override
    public void configureMessageBroker(MessageBrokerRegistry registry) {
        // "topic" is the prefix for broadcasting messages (like a group chat)
        // "queue" is the prefix for private 1-on-1 messages
        registry.enableSimpleBroker("/topic", "/queue");

        // This is the prefix for messages sent FROM the user TO the server
        registry.setApplicationDestinationPrefixes("/app");
    }
}