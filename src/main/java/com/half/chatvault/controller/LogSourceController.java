package com.half.chatvault.controller;

import com.half.chatvault.dto.LogSourceDto;
import com.half.chatvault.service.LogSourceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/sources")
@RequiredArgsConstructor
@Tag(name = "Log Sources", description = "APIs for managing log sources")
@SecurityRequirement(name = "bearerAuth")
public class LogSourceController {

    private final LogSourceService logSourceService;

    @GetMapping
    @Operation(summary = "Get all log sources for current user")
    public ResponseEntity<Page<LogSourceDto>> getAllLogSources(
            @RequestParam(required = false) String search,
            Pageable pageable
    ) {
        Long userId = getCurrentUserId();
        if (search != null && !search.trim().isEmpty()) {
            return ResponseEntity.ok(logSourceService.searchByUserIdAndName(userId, search, pageable)
                    .map(LogSourceDto::fromEntity));
        }
        return ResponseEntity.ok(logSourceService.findByUserId(userId, pageable)
                .map(LogSourceDto::fromEntity));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get log source by ID")
    public ResponseEntity<LogSourceDto> getLogSourceById(@PathVariable Long id) {
        return ResponseEntity.ok(LogSourceDto.fromEntity(logSourceService.findById(id)));
    }

    @PostMapping
    @Operation(summary = "Create a new log source")
    public ResponseEntity<LogSourceDto> createLogSource(
            @Valid @RequestBody LogSourceDto logSourceDto
    ) {
        Long userId = getCurrentUserId();
        LogSourceDto createdSource = LogSourceDto.fromEntity(
                logSourceService.create(logSourceDto, userId));
        
        return ResponseEntity.created(
                URI.create("/api/sources/" + createdSource.getId()))
                .body(createdSource);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Update a log source")
    public ResponseEntity<LogSourceDto> updateLogSource(
            @PathVariable Long id,
            @Valid @RequestBody LogSourceDto logSourceDto
    ) {
        Long userId = getCurrentUserId();
        LogSourceDto updatedSource = LogSourceDto.fromEntity(
                logSourceService.update(id, logSourceDto, userId));
        
        return ResponseEntity.ok(updatedSource);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Delete a log source")
    public ResponseEntity<Void> deleteLogSource(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        logSourceService.delete(id, userId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/toggle-status")
    @Operation(summary = "Toggle log source active status")
    public ResponseEntity<LogSourceDto> toggleLogSourceStatus(@PathVariable Long id) {
        Long userId = getCurrentUserId();
        return ResponseEntity.ok(LogSourceDto.fromEntity(
                logSourceService.toggleStatus(id, userId)));
    }

    @GetMapping("/types")
    @Operation(summary = "Get all log source types")
    public ResponseEntity<List<String>> getLogSourceTypes() {
        return ResponseEntity.ok(List.of(
                "IRC", "DISCORD", "SLACK", "SCRAPER", "OTHER"
        ));
    }

    private Long getCurrentUserId() {
        // Implementation to get current user ID from security context
        // This is a placeholder - you'll need to implement this based on your auth setup
        return 1L; // Replace with actual implementation
    }
}
