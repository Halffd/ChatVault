package com.half.chatvault.controller;

import com.half.chatvault.dto.LogEntryDto;
import com.half.chatvault.service.LogEntryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;
import java.util.List;
import java.util.Set;
import java.util.Map;
import java.util.HashMap;

@RestController
@RequestMapping("/api/entries")
@RequiredArgsConstructor
@Tag(name = "Log Entries", description = "APIs for managing log entries")
@SecurityRequirement(name = "bearerAuth")
public class LogEntryController {

    private final LogEntryService logEntryService;

    @GetMapping
    @Operation(summary = "Get all log entries with optional filtering")
    public ResponseEntity<Page<LogEntryDto>> getLogEntries(
            @RequestParam(required = false) Long sourceId,
            @RequestParam(required = false) String search,
            @RequestParam(required = false) String sender,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) Instant endDate,
            @RequestParam(required = false) Set<String> tags,
            Pageable pageable
    ) {
        Long userId = getCurrentUserId();
        
        if (sourceId != null) {
            if (search != null) {
                return ResponseEntity.ok(
                    logEntryService.searchInSourceByMessage(sourceId, search, userId, pageable)
                        .map(LogEntryDto::fromEntity)
                );
            } else if (sender != null) {
                return ResponseEntity.ok(
                    logEntryService.findBySourceIdAndSender(sourceId, sender, userId, pageable)
                        .map(LogEntryDto::fromEntity)
                );
            } else if (startDate != null && endDate != null) {
                return ResponseEntity.ok(
                    logEntryService.findBySourceIdAndTimestampBetween(
                        sourceId, startDate, endDate, userId, pageable)
                        .map(LogEntryDto::fromEntity)
                );
            } else if (tags != null && !tags.isEmpty()) {
                return ResponseEntity.ok(
                    logEntryService.findBySourceIdAndTags(sourceId, tags, userId, pageable)
                        .map(LogEntryDto::fromEntity)
                );
            } else {
                return ResponseEntity.ok(
                    logEntryService.findBySourceId(sourceId, userId, pageable)
                        .map(LogEntryDto::fromEntity)
                );
            }
        } else {
            return ResponseEntity.ok(
                logEntryService.findByUserId(userId, pageable)
                    .map(LogEntryDto::fromEntity)
            );
        }
    }

    @PostMapping
    @Operation(summary = "Create a new log entry")
    public ResponseEntity<LogEntryDto> createLogEntry(
            @Valid @RequestBody LogEntryDto logEntryDto,
            @RequestParam Long sourceId
    ) {
        Long userId = getCurrentUserId();
        LogEntryDto createdEntry = LogEntryDto.fromEntity(
                logEntryService.create(logEntryDto, sourceId, userId));
        
        return ResponseEntity.created(
                URI.create("/api/entries/" + createdEntry.getId()))
                .body(createdEntry);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get log entry by ID")
    public ResponseEntity<LogEntryDto> getLogEntryById(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(LogEntryDto.fromEntity(
                logEntryService.findByIdWithAttachments(id, userId)));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a log entry")
    public ResponseEntity<LogEntryDto> updateLogEntry(
            @PathVariable Long id,
            @Valid @RequestBody LogEntryDto logEntryDto
    ) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(LogEntryDto.fromEntity(
                logEntryService.update(id, logEntryDto, userId)));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a log entry")
    public ResponseEntity<Void> deleteLogEntry(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        logEntryService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/senders")
    @Operation(summary = "Get distinct senders for a log source")
    public ResponseEntity<List<String>> getSendersBySource(
            @RequestParam Long sourceId
    ) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(logEntryService.findDistinctSendersBySourceId(sourceId, userId));
    }

    @GetMapping("/channels")
    @Operation(summary = "Get distinct channels for a log source")
    public ResponseEntity<List<String>> getChannelsBySource(
            @RequestParam Long sourceId
    ) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(logEntryService.findDistinctChannelsBySourceId(sourceId, userId));
    }

    @GetMapping("/stats")
    @Operation(summary = "Get statistics for a log source")
    public ResponseEntity<Map<String, Object>> getLogSourceStats(
            @RequestParam Long sourceId
    ) {
        Long userId = getCurrentUserId();
        Map<String, Object> stats = new HashMap<>();
        
        stats.put("totalEntries", logEntryService.countBySourceId(sourceId, userId));
        stats.put("oldestLog", logEntryService.findOldestLogTimestamp(sourceId, userId));
        stats.put("newestLog", logEntryService.findNewestLogTimestamp(sourceId, userId));
        
        return ResponseEntity.ok(stats);
    }

    private Long getCurrentUserId() {
        // Implementation to get current user ID from security context
        // This is a placeholder - you'll need to implement this based on your auth setup
        return 1L; // Replace with actual implementation
    }
}
