package com.half.chatvault.repository;

import com.half.chatvault.model.LogAttachment;
import com.half.chatvault.model.LogEntry;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogAttachmentRepository extends JpaRepository<LogAttachment, Long> {
    
    List<LogAttachment> findByLogEntryId(Long logEntryId);
    
    @Query("SELECT a FROM LogAttachment a WHERE a.logEntry.id = :entryId AND a.fileType LIKE :fileType%")
    List<LogAttachment> findByLogEntryIdAndFileTypeStartsWith(
        @Param("entryId") Long entryId,
        @Param("fileType") String fileType
    );
    
    @Query("SELECT a FROM LogAttachment a WHERE a.logEntry.id = :entryId ORDER BY a.fileSize DESC")
    List<LogAttachment> findByLogEntryIdOrderByFileSizeDesc(@Param("entryId") Long entryId);
    
    @Query("SELECT a FROM LogAttachment a WHERE a.logEntry = :entry AND a.fileType = :fileType")
    List<LogAttachment> findByLogEntryAndFileType(
        @Param("entry") LogEntry entry,
        @Param("fileType") String fileType
    );
    
    @Query("SELECT a FROM LogAttachment a WHERE a.logEntry.id IN :entryIds")
    List<LogAttachment> findByLogEntryIds(@Param("entryIds") List<Long> entryIds);
    
    @Query("SELECT a FROM LogAttachment a LEFT JOIN FETCH a.logEntry WHERE a.id = :id")
    Optional<LogAttachment> findByIdWithLogEntry(@Param("id") Long id);
    
    @Query("SELECT COUNT(a) FROM LogAttachment a WHERE a.logEntry.source.id = :sourceId")
    long countBySourceId(@Param("sourceId") Long sourceId);
    
    @Query("SELECT SUM(a.fileSize) FROM LogAttachment a WHERE a.logEntry.source.id = :sourceId")
    Long sumFileSizeBySourceId(@Param("sourceId") Long sourceId);
    
    @Query("SELECT a FROM LogAttachment a WHERE a.logEntry.source.id = :sourceId ORDER BY a.fileSize DESC LIMIT 10")
    List<LogAttachment> findTop10BySourceIdOrderByFileSizeDesc(@Param("sourceId") Long sourceId);
}
