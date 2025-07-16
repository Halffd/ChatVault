package com.half.chatvault.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonInclude;
import com.half.chatvault.model.LogEntry;
import io.swagger.v3.oas.annotations.media.ArraySchema;
import io.swagger.v3.oas.annotations.media.Schema;
import java.time.Instant;
import java.util.Set;
import java.util.stream.Collectors;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Log entry information")
public class LogEntryDto extends BaseDto {

    private String message;
    private LogEntry.LogLevel level = LogEntry.LogLevel.INFO;
    private String channel;
    private String sender;
    private String rawData;
    private Long sourceId;
    private Long userId;
    private Set<LogAttachmentDto> attachments;
    private Set<String> tags;
    private Instant logTimestamp;

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public LogEntry.LogLevel getLevel() {
        return level;
    }

    public void setLevel(LogEntry.LogLevel level) {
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

    public Long getSourceId() {
        return sourceId;
    }

    public void setSourceId(Long sourceId) {
        this.sourceId = sourceId;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public Set<LogAttachmentDto> getAttachments() {
        return attachments;
    }

    public void setAttachments(Set<LogAttachmentDto> attachments) {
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
    
    // Static mapper method for converting entity to DTO
    public static LogEntryDto fromEntity(LogEntry entry) {
        if (entry == null) return null;
        
        LogEntryDto dto = new LogEntryDto();
        dto.setId(entry.getId());
        dto.setMessage(entry.getMessage());
        dto.setLevel(entry.getLevel());
        dto.setChannel(entry.getChannel());
        dto.setSender(entry.getSender());
        dto.setRawData(entry.getRawData());
        dto.setLogTimestamp(entry.getLogTimestamp());
        dto.setCreatedAt(entry.getCreatedAt());
        dto.setUpdatedAt(entry.getUpdatedAt());
        
        if (entry.getSource() != null) {
            dto.setSourceId(entry.getSource().getId());
        }
        
        if (entry.getUser() != null) {
            dto.setUserId(entry.getUser().getId());
        }
        
        if (entry.getAttachments() != null && !entry.getAttachments().isEmpty()) {
            dto.setAttachments(
                entry.getAttachments().stream()
                    .map(LogAttachmentDto::fromEntity)
                    .collect(Collectors.toSet())
            );
        }
        
        if (entry.getTags() != null && !entry.getTags().isEmpty()) {
            dto.setTags(entry.getTags());
        }
        
        return dto;
    }
    
    // Convert DTO to Entity
    public LogEntry toEntity() {
        LogEntry entry = new LogEntry();
        entry.setId(this.getId());
        entry.setMessage(this.getMessage());
        entry.setLevel(this.getLevel());
        entry.setChannel(this.getChannel());
        entry.setSender(this.getSender());
        entry.setRawData(this.getRawData());
        
        if (this.getLogTimestamp() != null) {
            entry.setLogTimestamp(this.getLogTimestamp());
        }
        
        if (this.getTags() != null) {
            entry.setTags(this.getTags());
        }
        
        // Note: source, user, and attachments should be set in the service layer
        
        return entry;
    }
}
