package com.half.chatvault.dto;

import com.half.chatvault.model.LogAttachment;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Schema(description = "Log attachment information")
public class LogAttachmentDto extends BaseDto {
    
    @NotBlank(message = "File name is required")
    @Schema(description = "Original file name", example = "screenshot.png", required = true)
    private String fileName;
    
    @NotBlank(message = "File type is required")
    @Schema(description = "MIME type of the file", example = "image/png", required = true)
    private String fileType;
    
    @Schema(description = "File size in bytes", example = "1024")
    private Long fileSize;
    
    @Schema(description = "Path to the stored file")
    private String filePath;
    
    @Schema(description = "Description of the attachment")
    private String description;
    
    @Schema(description = "Additional metadata in JSON format")
    private String metadata;
    
    // Static mapper method
    public static LogAttachmentDto fromEntity(LogAttachment attachment) {
        if (attachment == null) return null;
        
        LogAttachmentDto dto = new LogAttachmentDto();
        dto.setId(attachment.getId());
        dto.setFileName(attachment.getFileName());
        dto.setFileType(attachment.getFileType());
        dto.setFileSize(attachment.getFileSize());
        dto.setFilePath(attachment.getFilePath());
        dto.setDescription(attachment.getDescription());
        dto.setMetadata(attachment.getMetadata());
        dto.setCreatedAt(attachment.getCreatedAt());
        dto.setUpdatedAt(attachment.getUpdatedAt());
        
        return dto;
    }
    
    // Convert DTO to Entity
    public LogAttachment toEntity() {
        LogAttachment attachment = new LogAttachment();
        attachment.setId(this.getId());
        attachment.setFileName(this.getFileName());
        attachment.setFileType(this.getFileType());
        attachment.setFileSize(this.getFileSize());
        attachment.setFilePath(this.getFilePath());
        attachment.setDescription(this.getDescription());
        attachment.setMetadata(this.getMetadata());
        
        return attachment;
    }
}
