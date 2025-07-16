package com.half.chatvault.controller;

import com.half.chatvault.event.LogMessageEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.messaging.handler.annotation.MessageMapping;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Controller;

@Controller
public class LogWebSocketController {

    private static final Logger logger = LoggerFactory.getLogger(LogWebSocketController.class);
    private final ApplicationEventPublisher eventPublisher;

    public LogWebSocketController(ApplicationEventPublisher eventPublisher) {
        this.eventPublisher = eventPublisher;
    }

    @MessageMapping("/log")
    public void logMessage(@Payload String message) {
        logger.info("Received WebSocket message: {}", message);
        // Publish the event which will be handled by LogEventListener
        eventPublisher.publishEvent(new LogMessageEvent(this, message));
    }
}
