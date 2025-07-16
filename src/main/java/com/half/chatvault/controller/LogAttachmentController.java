package com.half.chatvault.controller;

import com.half.chatvault.dto.LogAttachmentDto;
import com.half.chatvault.service.LogAttachmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.URI;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/attachments")
@RequiredArgsConstructor
@Tag(name = "Attachments", description = "APIs for managing log entry attachments")
@SecurityRequirement(name = "bearerAuth")
public class LogAttachmentController {

    private final LogAttachmentService attachmentService;

    @PostMapping(consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "Upload a file attachment")
    public ResponseEntity<LogAttachmentDto> uploadAttachment(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long logEntryId
    ) throws IOException {
        Long userId = getCurrentUserId();
        LogAttachmentDto attachment = LogAttachmentDto.fromEntity(
                attachmentService.uploadFile(file, logEntryId, userId));
        
        return ResponseEntity.created(
                URI.create("/api/attachments/" + attachment.getId()))
                .body(attachment);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get attachment by ID")
    public ResponseEntity<Resource> getAttachment(@PathVariable Long id) throws IOException {
        Long userId = getCurrentUserId();
        Resource resource = attachmentService.loadFileAsResource(id, userId);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + resource.getFilename() + "\"")
                .body(resource);
    }

    @GetMapping("/entry/{logEntryId}")
    @Operation(summary = "Get all attachments for a log entry")
    public ResponseEntity<List<LogAttachmentDto>> getAttachmentsByLogEntry(
            @PathVariable Long logEntryId
    ) {
        Long userId = getCurrentUserId();
        List<LogAttachmentDto> attachments = attachmentService.findByLogEntryId(logEntryId, userId)
                .stream()
                .map(LogAttachmentDto::fromEntity)
                .toList();
        
        return ResponseEntity.ok(attachments);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update attachment metadata")
    public ResponseEntity<LogAttachmentDto> updateAttachment(
            @PathVariable Long id,
            @Valid @RequestBody LogAttachmentDto attachmentDto
    ) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(LogAttachmentDto.fromEntity(
                attachmentService.update(id, attachmentDto, userId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete an attachment")
    public ResponseEntity<Void> deleteAttachment(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        attachmentService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/stats")
    @Operation(summary = "Get attachment statistics for a log source")
    public ResponseEntity<Map<String, Object>> getAttachmentStats(
            @RequestParam Long sourceId
    ) {
        Long userId = getCurrentUserId();
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalAttachments", attachmentService.countBySourceId(sourceId, userId));
        stats.put("totalSize", attachmentService.getTotalStorageUsedByUser(userId));
        
        return ResponseEntity.ok(stats);
    }

    private Long getCurrentUserId() {
        // Implementation to get current user ID from security context
        // This is a placeholder - you'll need to implement this based on your auth setup
        return 1L; // Replace with actual implementation
    }
}
