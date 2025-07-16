package com.half.chatvault.service;

import com.half.chatvault.dto.LogSourceDto;
import com.half.chatvault.exception.ResourceNotFoundException;
import com.half.chatvault.model.LogSource;
import com.half.chatvault.model.User;
import com.half.chatvault.repository.LogSourceRepository;
import com.half.chatvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class LogSourceService {

    private final LogSourceRepository logSourceRepository;
    private final UserRepository userRepository;
    private final UserService userService;

    @Transactional(readOnly = true)
    public LogSource findById(Long id) {
        return logSourceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LogSource not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public LogSource findByIdWithLogEntries(Long id) {
        return logSourceRepository.findByIdWithLogEntries(id)
                .orElseThrow(() -> new ResourceNotFoundException("LogSource not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public Page<LogSource> findByUserId(Long userId, Pageable pageable) {
        return logSourceRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<LogSource> findByUserIdAndType(Long userId, LogSource.SourceType type) {
        return logSourceRepository.findByUserIdAndType(userId, type);
    }

    @Transactional
    public LogSource create(LogSourceDto logSourceDto, Long userId) {
        User user = userService.findById(userId);
        
        // Check if a log source with the same name already exists for this user
        if (logSourceRepository.existsByUserIdAndName(userId, logSourceDto.getName())) {
            throw new IllegalArgumentException("A log source with this name already exists for this user");
        }
        
        LogSource logSource = logSourceDto.toEntity();
        user.addLogSource(logSource);
        
        return logSourceRepository.save(logSource);
    }

    @Transactional
    public LogSource update(Long id, LogSourceDto logSourceDto, Long userId) {
        LogSource existingSource = findById(id);
        
        // Verify ownership
        if (!existingSource.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogSource not found with id: " + id);
        }
        
        // Check if name is being changed and if it's already taken
        if (!existingSource.getName().equals(logSourceDto.getName()) && 
            logSourceRepository.existsByUserIdAndName(userId, logSourceDto.getName())) {
            throw new IllegalArgumentException("A log source with this name already exists");
        }
        
        existingSource.setName(logSourceDto.getName());
        existingSource.setDescription(logSourceDto.getDescription());
        existingSource.setType(logSourceDto.getType());
        existingSource.setMetadata(logSourceDto.getMetadata());
        
        if (logSourceDto.getIsActive() != null) {
            existingSource.setActive(logSourceDto.getIsActive());
        }
        
        return logSourceRepository.save(existingSource);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        LogSource logSource = findById(id);
        
        // Verify ownership
        if (!logSource.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogSource not found with id: " + id);
        }
        
        logSourceRepository.delete(logSource);
    }

    @Transactional(readOnly = true)
    public Page<LogSource> searchByUserIdAndName(Long userId, String searchTerm, Pageable pageable) {
        return logSourceRepository.searchByUserIdAndName(userId, searchTerm, pageable);
    }

    @Transactional(readOnly = true)
    public List<LogSource> findByUserIdAndActiveStatus(Long userId, boolean isActive) {
        return logSourceRepository.findByUserIdAndActiveStatus(userId, isActive);
    }

    @Transactional
    public LogSource toggleStatus(Long id, Long userId) {
        LogSource logSource = findById(id);
        
        // Verify ownership
        if (!logSource.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogSource not found with id: " + id);
        }
        
        logSource.setActive(!logSource.getIsActive());
        return logSourceRepository.save(logSource);
    }
}
