package com.half.chatvault.service;

import com.half.chatvault.dto.LogAttachmentDto;
import com.half.chatvault.exception.ResourceNotFoundException;
import com.half.chatvault.model.LogAttachment;
import com.half.chatvault.model.LogEntry;
import com.half.chatvault.model.User;
import com.half.chatvault.repository.LogAttachmentRepository;
import com.half.chatvault.repository.LogEntryRepository;
import com.half.chatvault.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class LogAttachmentService {

    private final LogAttachmentRepository logAttachmentRepository;
    private final LogEntryRepository logEntryRepository;
    private final UserRepository userRepository;
    private final LogEntryService logEntryService;
    private final UserService userService;
    
    private final Path fileStorageLocation = Paths.get("uploads").toAbsolutePath().normalize();

    @Transactional(readOnly = true)
    public LogAttachment findById(Long id) {
        return logAttachmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("LogAttachment not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<LogAttachment> findByLogEntryId(Long logEntryId, Long userId) {
        // Verify ownership
        LogEntry logEntry = logEntryService.findById(logEntryId);
        if (!logEntry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + logEntryId);
        }
        
        return logAttachmentRepository.findByLogEntryId(logEntryId);
    }

    @Transactional
    public LogAttachment create(LogAttachmentDto logAttachmentDto, Long logEntryId, Long userId) {
        LogEntry logEntry = logEntryService.findById(logEntryId);
        
        // Verify ownership
        if (!logEntry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + logEntryId);
        }
        
        LogAttachment attachment = logAttachmentDto.toEntity();
        logEntry.addAttachment(attachment);
        
        return logAttachmentRepository.save(attachment);
    }

    @Transactional
    public LogAttachment uploadFile(MultipartFile file, Long logEntryId, Long userId) throws IOException {
        LogEntry logEntry = logEntryService.findById(logEntryId);
        
        // Verify ownership
        if (!logEntry.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogEntry not found with id: " + logEntryId);
        }
        
        // Create upload directory if it doesn't exist
        if (!Files.exists(fileStorageLocation)) {
            Files.createDirectories(fileStorageLocation);
        }
        
        // Generate a unique filename
        String originalFilename = StringUtils.cleanPath(Objects.requireNonNull(file.getOriginalFilename()));
        String fileExtension = "";
        if (originalFilename.contains(".")) {
            fileExtension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String storedFilename = UUID.randomUUID().toString() + fileExtension;
        
        // Save file to disk
        Path targetLocation = fileStorageLocation.resolve(storedFilename);
        Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
        
        // Create attachment record
        LogAttachment attachment = new LogAttachment();
        attachment.setFileName(originalFilename);
        attachment.setFileType(file.getContentType());
        attachment.setFileSize(file.getSize());
        attachment.setFilePath(targetLocation.toString());
        attachment.setLogEntry(logEntry);
        
        logEntry.addAttachment(attachment);
        return logAttachmentRepository.save(attachment);
    }

    @Transactional(readOnly = true)
    public Resource loadFileAsResource(Long attachmentId, Long userId) throws MalformedURLException {
        LogAttachment attachment = findById(attachmentId);
        
        // Verify ownership
        if (!attachment.getLogEntry().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Attachment not found with id: " + attachmentId);
        }
        
        Path filePath = Paths.get(attachment.getFilePath()).normalize();
        Resource resource = new UrlResource(filePath.toUri());
        
        if (resource.exists()) {
            return resource;
        } else {
            throw new ResourceNotFoundException("File not found: " + attachment.getFileName());
        }
    }

    @Transactional
    public LogAttachment update(Long id, LogAttachmentDto logAttachmentDto, Long userId) {
        LogAttachment existingAttachment = findById(id);
        
        // Verify ownership
        if (!existingAttachment.getLogEntry().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Attachment not found with id: " + id);
        }
        
        existingAttachment.setDescription(logAttachmentDto.getDescription());
        existingAttachment.setMetadata(logAttachmentDto.getMetadata());
        
        return logAttachmentRepository.save(existingAttachment);
    }

    @Transactional
    public void delete(Long id, Long userId) {
        LogAttachment attachment = findById(id);
        
        // Verify ownership
        if (!attachment.getLogEntry().getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("Attachment not found with id: " + id);
        }
        
        try {
            // Delete file from disk
            Path filePath = Paths.get(attachment.getFilePath());
            Files.deleteIfExists(filePath);
        } catch (IOException e) {
            throw new RuntimeException("Could not delete file: " + attachment.getFileName(), e);
        }
        
        logAttachmentRepository.delete(attachment);
    }

    @Transactional(readOnly = true)
    public long countBySourceId(Long sourceId, Long userId) {
        // Verify ownership
        LogSource source = logSourceService.findById(sourceId);
        if (!source.getUser().getId().equals(userId)) {
            throw new ResourceNotFoundException("LogSource not found with id: " + sourceId);
        }
        
        return logAttachmentRepository.countBySourceId(sourceId);
    }

    @Transactional(readOnly = true)
    public Long getTotalStorageUsedByUser(Long userId) {
        User user = userService.findById(userId);
        return logAttachmentRepository.sumFileSizeBySourceId(userId);
    }

    private final LogSourceService logSourceService;
}
