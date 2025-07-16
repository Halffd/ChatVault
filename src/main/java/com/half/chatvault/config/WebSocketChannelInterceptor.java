package com.half.chatvault.config;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.messaging.Message;
import org.springframework.messaging.MessageChannel;
import org.springframework.messaging.simp.stomp.StompCommand;
import org.springframework.messaging.simp.stomp.StompHeaderAccessor;
import org.springframework.messaging.support.ChannelInterceptor;
import org.springframework.stereotype.Component;

@Component
public class WebSocketChannelInterceptor implements ChannelInterceptor {

    private static final Logger logger = LoggerFactory.getLogger(WebSocketChannelInterceptor.class);

    @Override
    public Message<?> preSend(Message<?> message, MessageChannel channel) {
        StompHeaderAccessor accessor = StompHeaderAccessor.wrap(message);
        
        if (StompCommand.CONNECT.equals(accessor.getCommand())) {
            logger.debug("WebSocket connection established: {}", accessor.getSessionId());
        } else if (StompCommand.DISCONNECT.equals(accessor.getCommand())) {
            logger.debug("WebSocket connection closed: {}", accessor.getSessionId());
        } else if (StompCommand.SUBSCRIBE.equals(accessor.getCommand())) {
            logger.debug("New subscription: {} to {}", accessor.getSessionId(), accessor.getDestination());
        } else if (StompCommand.SEND.equals(accessor.getCommand())) {
            logger.debug("New message from {} to {}", accessor.getSessionId(), accessor.getDestination());
        }
        
        return message;
    }
}
