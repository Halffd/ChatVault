package com.half.chatvault.service;

import com.half.chatvault.dto.LogEntryDto;
import com.half.chatvault.exception.ResourceNotFoundException;
import com.half.chatvault.model.LogEntry;
import com.half.chatvault.model.LogSource;
import com.half.chatvault.model.User;
import com.half.chatvault.repository.LogEntryRepository;
import com.half.chatvault.repository.LogSourceRepository;
import com.half.chatvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
public class LogEntryService {

    private final LogEntryRepository logEntryRepository;
    private final LogSourceRepository logSourceRepository;
    private final UserRepository userRepository;
    private final LogSourceService logSourceService;
    private final UserService userService;

    @Transactional(readOnly = true)
    public LogEntry findById(Long id) {
        return logEntryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LogEntry not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> findBySourceId(Long sourceId, Long userId, Pageable pageable) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findBySourceId(sourceId, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> findByUserId(Long userId, Pageable pageable) {
        return logEntryRepository.findByUserId(userId, pageable);
    }

    @Transactional
    public LogEntry create(LogEntryDto logEntryDto, Long sourceId, Long userId) {
        LogSource logSource = logSourceService.findById(sourceId);
        User user = userService.findById(userId);

        // Verify ownership
        if (!logSource.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogSource not found with id: " + sourceId);
        }

        LogEntry logEntry = logEntryDto.toEntity();
        logEntry.setSource(logSource);
        logEntry.setUser(user);

        // Set log timestamp to now if not provided
        if (logEntry.getLogTimestamp() == null) {
            logEntry.setLogTimestamp(Instant.now());
        }

        return logEntryRepository.save(logEntry);
    }

    @Transactional
    public LogEntry update(Long id, LogEntryDto logEntryDto, Long userId) {
        LogEntry existingEntry = findById(id);

        // Verify ownership
        if (!existingEntry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + id);
        }

        // Update fields
        existingEntry.setMessage(logEntryDto.getMessage());
        existingEntry.setLevel(logEntryDto.getLevel());
        existingEntry.setChannel(logEntryDto.getChannel());
        existingEntry.setSender(logEntryDto.getSender());
        existingEntry.setRawData(logEntryDto.getRawData());

        if (logEntryDto.getLogTimestamp() != null) {
            existingEntry.setLogTimestamp(logEntryDto.getLogTimestamp());
        }

        // Update tags if provided
        if (logEntryDto.getTags() != null) {
            existingEntry.getTags().clear();
            existingEntry.getTags().addAll(logEntryDto.getTags());
        }

        return logEntryRepository.save(existingEntry);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        LogEntry logEntry = findById(id);

        // Verify ownership
        if (!logEntry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + id);
        }

        logEntryRepository.delete(logEntry);
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> searchInSourceByMessage(Long sourceId, String searchTerm, Long userId, Pageable pageable) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.searchInSourceByMessage(sourceId, searchTerm, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> findBySourceIdAndSender(Long sourceId, String sender, Long userId, Pageable pageable) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findBySourceIdAndSender(sourceId, sender, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> findBySourceIdAndTimestampBetween(
            Long sourceId, Instant startDate, Instant endDate, Long userId, Pageable pageable) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findBySourceIdAndTimestampBetween(sourceId, startDate, endDate, pageable);
    }

    @Transactional(readOnly = true)
    public Page<LogEntry> findBySourceIdAndTags(Long sourceId, Set<String> tags, Long userId, Pageable pageable) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findBySourceIdAndTags(sourceId, tags, (long) tags.size(), pageable);
    }

    @Transactional(readOnly = true)
    public List<String> findDistinctSendersBySourceId(Long sourceId, Long userId) {
        // Verify ownership
        LogSource source = logSourceService.findById(sourceId);
        return logEntryRepository.findDistinctSendersBySource(source);
    }

    @Transactional(readOnly = true)
    public List<String> findDistinctChannelsBySourceId(Long sourceId, Long userId) {
        // Verify ownership
        LogSource source = logSourceService.findById(sourceId);
        return logEntryRepository.findDistinctChannelsBySource(source);
    }

    @Transactional(readOnly = true)
    public long countBySourceId(Long sourceId, Long userId) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.countBySourceId(sourceId);
    }

    @Transactional(readOnly = true)
    public Instant findOldestLogTimestamp(Long sourceId, Long userId) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findOldestLogTimestamp(sourceId)
                .orElse(Instant.now());
    }

    @Transactional(readOnly = true)
    public Instant findNewestLogTimestamp(Long sourceId, Long userId) {
        // Verify ownership
        logSourceService.findById(sourceId);
        return logEntryRepository.findNewestLogTimestamp(sourceId)
                .orElse(Instant.now());
    }

    @Transactional(readOnly = true)
    public LogEntry findByIdWithAttachments(Long id, Long userId) {
        LogEntry entry = logEntryRepository.findByIdWithAttachments(id)
                .orElseThrow(() -> new ResourceNotFoundException("LogEntry not found with id: " + id));

        // Verify ownership
        if (!entry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + id);
        }

        return entry;
    }
}
