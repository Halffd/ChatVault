package com.half.chatvault.model;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.Setter;

import java.time.Instant;
import java.util.HashSet;
import java.util.Set;

@Entity
@Table(name = "log_entries")
@Getter
@Setter
public class LogEntry extends BaseEntity {
    public enum LogLevel {
        TRACE,
        DEBUG,
        INFO,
        WARN,
        ERROR,
        FATAL
    }

    @Column(nullable = false, columnDefinition = "TEXT")
    private String message;
    
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private LogLevel level = LogLevel.INFO;
    
    @Column(nullable = false)
    private String channel;
    
    private String sender;
    
    @Column(columnDefinition = "TEXT")
    private String rawData;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "source_id", nullable = false)
    private LogSource source;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
    
    @OneToMany(mappedBy = "logEntry", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<LogAttachment> attachments = new HashSet<>();
    
    @ElementCollection
    @CollectionTable(name = "log_tags", joinColumns = @JoinColumn(name = "log_entry_id"))
    @Column(name = "tag")
    private Set<String> tags = new HashSet<>();
    
    // Timestamp from the log itself, not when it was stored
    @Column(nullable = false)
    private Instant logTimestamp = Instant.now();

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LogLevel getLevel() {
        return level;
    }

    public void setLevel(LogLevel level) {
        this.level = level;
    }

    public String getChannel() {
        return channel;
    }

    public void setChannel(String channel) {
        this.channel = channel;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getRawData() {
        return rawData;
    }

    public void setRawData(String rawData) {
        this.rawData = rawData;
    }

    public LogSource getSource() {
        return source;
    }

    public void setSource(LogSource source) {
        this.source = source;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }

    public Set<LogAttachment> getAttachments() {
        return attachments;
    }

    public void setAttachments(Set<LogAttachment> attachments) {
        this.attachments = attachments;
    }

    public Set<String> getTags() {
        return tags;
    }

    public void setTags(Set<String> tags) {
        this.tags = tags;
    }

    public Instant getLogTimestamp() {
        return logTimestamp;
    }

    public void setLogTimestamp(Instant logTimestamp) {
        this.logTimestamp = logTimestamp;
    }
    
    // Helper methods for bidirectional relationship
    public void addAttachment(LogAttachment attachment) {
        attachments.add(attachment);
        attachment.setLogEntry(this);
    }
    
    public void removeAttachment(LogAttachment attachment) {
        attachments.remove(attachment);
        attachment.setLogEntry(null);
    }
    
    public void addTag(String tag) {
        tags.add(tag);
    }
    
    public void removeTag(String tag) {
        tags.remove(tag);
    }
}
