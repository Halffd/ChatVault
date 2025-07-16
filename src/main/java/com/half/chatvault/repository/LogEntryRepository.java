package com.half.chatvault.repository;

import com.half.chatvault.model.LogEntry;
import com.half.chatvault.model.LogSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;

@Repository
public interface LogEntryRepository extends JpaRepository<LogEntry, Long> {
    
    Page<LogEntry> findBySourceId(Long sourceId, Pageable pageable);
    
    Page<LogEntry> findByUserId(Long userId, Pageable pageable);
    
    Page<LogEntry> findBySourceIdAndLevel(Long sourceId, LogEntry.LogLevel level, Pageable pageable);
    
    @Query("SELECT e FROM LogEntry e WHERE e.source.id = :sourceId AND LOWER(e.message) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<LogEntry> searchInSourceByMessage(
        @Param("sourceId") Long sourceId, 
        @Param("searchTerm") String searchTerm, 
        Pageable pageable
    );
    
    @Query("SELECT e FROM LogEntry e WHERE e.source.id = :sourceId AND e.sender = :sender")
    Page<LogEntry> findBySourceIdAndSender(
        @Param("sourceId") Long sourceId, 
        @Param("sender") String sender, 
        Pageable pageable
    );
    
    @Query("SELECT e FROM LogEntry e WHERE e.source.id = :sourceId AND e.logTimestamp BETWEEN :startDate AND :endDate")
    Page<LogEntry> findBySourceIdAndTimestampBetween(
        @Param("sourceId") Long sourceId,
        @Param("startDate") Instant startDate,
        @Param("endDate") Instant endDate,
        Pageable pageable
    );
    
    @Query("SELECT e FROM LogEntry e JOIN e.tags t WHERE e.source.id = :sourceId AND t IN :tags GROUP BY e HAVING COUNT(t) = :tagCount")
    Page<LogEntry> findBySourceIdAndTags(
        @Param("sourceId") Long sourceId,
        @Param("tags") List<String> tags,
        @Param("tagCount") long tagCount,
        Pageable pageable
    );
    
    @Query("SELECT e FROM LogEntry e LEFT JOIN FETCH e.attachments WHERE e.id = :id")
    Optional<LogEntry> findByIdWithAttachments(@Param("id") Long id);
    
    @Query("SELECT e FROM LogEntry e LEFT JOIN FETCH e.source WHERE e.id = :id")
    Optional<LogEntry> findByIdWithSource(@Param("id") Long id);
    
    @Query("SELECT DISTINCT e.sender FROM LogEntry e WHERE e.source = :source")
    List<String> findDistinctSendersBySource(@Param("source") LogSource source);
    
    @Query("SELECT DISTINCT e.channel FROM LogEntry e WHERE e.source = :source")
    List<String> findDistinctChannelsBySource(@Param("source") LogSource source);
    
    @Query("SELECT COUNT(e) FROM LogEntry e WHERE e.source.id = :sourceId")
    long countBySourceId(@Param("sourceId") Long sourceId);
    
    @Query("SELECT MIN(e.logTimestamp) FROM LogEntry e WHERE e.source.id = :sourceId")
    Optional<Instant> findOldestLogTimestamp(@Param("sourceId") Long sourceId);
    
    @Query("SELECT MAX(e.logTimestamp) FROM LogEntry e WHERE e.source.id = :sourceId")
    Optional<Instant> findNewestLogTimestamp(@Param("sourceId") Long sourceId);
}
