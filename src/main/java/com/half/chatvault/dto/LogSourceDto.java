package com.half.chatvault.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.half.chatvault.model.LogSource;
import io.swagger.v3.oas.annotations.media.Schema;
import java.util.Set;
import java.util.stream.Collectors;

@JsonInclude(JsonInclude.Include.NON_NULL)
@Schema(description = "Log source information")
public class LogSourceDto extends BaseDto {

    private String name;
    private LogSource.SourceType type;
    private String description;
    private Long userId;
    private String metadata;
    private Boolean isActive = true;

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LogSource.SourceType getType() {
        return type;
    }

    public void setType(LogSource.SourceType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public LogSource.SourceType getType() {
        return type;
    }

    public void setType(LogSource.SourceType type) {
        this.type = type;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public Long getUserId() {
        return userId;
    }

    public void setUserId(Long userId) {
        this.userId = userId;
    }

    public String getMetadata() {
        return metadata;
    }

    public void setMetadata(String metadata) {
        this.metadata = metadata;
    }

    public Boolean getIsActive() {
        return isActive;
    }

    public void setIsActive(Boolean active) {
        isActive = active;
    }
    
    // Static mapper method
    public static LogSourceDto fromEntity(LogSource source) {
        if (source == null) return null;
        
        LogSourceDto dto = new LogSourceDto();
        dto.setId(source.getId());
        dto.setName(source.getName());
        dto.setType(source.getType());
        dto.setDescription(source.getDescription());
        dto.setMetadata(source.getMetadata());
        dto.setIsActive(source.isActive());
        dto.setCreatedAt(source.getCreatedAt());
        dto.setUpdatedAt(source.getUpdatedAt());
        
        if (source.getUser() != null) {
            dto.setUserId(source.getUser().getId());
        }
        
        return dto;
    }
    
    // Convert DTO to Entity
    public LogSource toEntity() {
        LogSource source = new LogSource();
        source.setId(this.getId());
        source.setName(this.getName());
        source.setType(this.getType());
        source.setDescription(this.getDescription());
        source.setMetadata(this.getMetadata());
        
        if (this.getIsActive() != null) {
            source.setIsActive(this.getIsActive());
        }
        
        return source;
    }
}
