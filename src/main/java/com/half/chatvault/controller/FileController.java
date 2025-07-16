package com.half.chatvault.controller;

import com.half.chatvault.model.FileMetadata;
import com.half.chatvault.service.FileStorageService;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.util.List;

@RestController
@RequestMapping("/api/files")
@RequiredArgsConstructor
public class FileController {

    private final FileStorageService fileStorageService;

    @PostMapping("/upload")
    public FileMetadata uploadFile(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "username", defaultValue = "anonymous") String username) {
        return fileStorageService.storeFile(file, username);
    }

    @GetMapping("/{fileId}")
    public ResponseEntity<Resource> downloadFile(@PathVariable Long fileId) {
        Resource resource = fileStorageService.loadFileAsResource(fileId);
        FileMetadata metadata = fileStorageService.getFileMetadata(fileId);
        
        return ResponseEntity.ok()
                .contentType(MediaType.APPLICATION_OCTET_STREAM)
                .header(HttpHeaders.CONTENT_DISPOSITION, 
                        "attachment; filename=\"" + metadata.getFileName() + "\"")
                .body(resource);
    }

    @GetMapping
    public List<FileMetadata> getAllFiles() {
        return fileStorageService.getAllFiles();
    }

    @GetMapping("/user/{username}")
    public List<FileMetadata> getUserFiles(@PathVariable String username) {
        return fileStorageService.getFilesByUser(username);
    }

    @DeleteMapping("/{fileId}")
    public void deleteFile(@PathVariable Long fileId) {
        fileStorageService.deleteFile(fileId);
    }
}
