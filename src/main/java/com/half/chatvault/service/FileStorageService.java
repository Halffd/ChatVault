package com.half.chatvault.service;

import com.half.chatvault.exception.FileStorageException;
import com.half.chatvault.model.FileMetadata;
import com.half.chatvault.repository.FileMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.io.Resource;
import org.springframework.core.io.UrlResource;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.net.MalformedURLException;
import java.nio.file.*;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Slf4j
public class FileStorageService {





    private final Path fileStorageLocation;
    private final FileMetadataRepository fileMetadataRepository;

    public FileMetadata storeFile(MultipartFile file, String uploadedBy) {
        try {
            // Generate a unique file name
            String originalFileName = StringUtils.cleanPath(file.getOriginalFilename());
            String fileExtension = "";
            if (originalFileName != null && originalFileName.contains(".")) {
                fileExtension = originalFileName.substring(originalFileName.lastIndexOf("."));
            }
            String fileName = UUID.randomUUID().toString() + fileExtension;
            
            // Copy file to the target location
            Path targetLocation = fileStorageLocation.resolve(fileName);
            Files.copy(file.getInputStream(), targetLocation, StandardCopyOption.REPLACE_EXISTING);
            
            // Save file metadata
            FileMetadata metadata = new FileMetadata(
                originalFileName,
                file.getContentType(),
                file.getSize(),
                targetLocation.toString(),
                uploadedBy
            );
            
            log.info("File stored successfully: {}", originalFileName);
            return fileMetadataRepository.save(metadata);
            
        } catch (IOException ex) {
            log.error("Could not store file: {}", file.getOriginalFilename(), ex);
            throw new FileStorageException("Could not store file " + file.getOriginalFilename() + ". Please try again!", ex);
        }
    }

    public Resource loadFileAsResource(Long fileId) {
        try {
            FileMetadata metadata = fileMetadataRepository.findById(fileId)
                .orElseThrow(() -> new RuntimeException("File not found with id " + fileId));
            
            Path filePath = Paths.get(metadata.getFilePath()).normalize();
            Resource resource = new UrlResource(filePath.toUri());
            
            if (resource.exists()) {
                return resource;
            } else {
                throw new RuntimeException("File not found " + metadata.getFileName());
            }
        } catch (MalformedURLException ex) {
            throw new RuntimeException("File not found", ex);
        }
    }

    public List<FileMetadata> getAllFiles() {
        return fileMetadataRepository.findAll();
    }

    public List<FileMetadata> getFilesByUser(String username) {
        return fileMetadataRepository.findByUploadedBy(username);
    }

    public void deleteFile(Long fileId) {
        FileMetadata metadata = fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new RuntimeException("File not found with id " + fileId));
        
        try {
            Files.deleteIfExists(Paths.get(metadata.getFilePath()));
            fileMetadataRepository.delete(metadata);
            log.info("File deleted: {}", metadata.getFileName());
        } catch (IOException ex) {
            throw new RuntimeException("Could not delete file: " + metadata.getFileName(), ex);
        }
    }
    
    public FileMetadata getFileMetadata(Long fileId) {
        return fileMetadataRepository.findById(fileId)
            .orElseThrow(() -> new RuntimeException("File not found with id " + fileId));
    }
}
