package com.half.chatvault.event;

import org.springframework.context.ApplicationEvent;

public class LogMessageEvent extends ApplicationEvent {
    private final String message;

    public LogMessageEvent(Object source, String message) {
        super(source);
        this.message = message;
    }

    public String getMessage() {
        return message;
    }
}
