package com.half.chatvault.repository;

import com.half.chatvault.model.FileMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface FileMetadataRepository extends JpaRepository<FileMetadata, Long> {
    List<FileMetadata> findByUploadedBy(String uploadedBy);
    List<FileMetadata> findByFileNameContainingIgnoreCase(String fileName);
}
