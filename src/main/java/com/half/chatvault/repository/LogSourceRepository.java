package com.half.chatvault.repository;

import com.half.chatvault.model.LogSource;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface LogSourceRepository extends JpaRepository<LogSource, Long> {
    
    List<LogSource> findByUserId(Long userId);
    
    Page<LogSource> findByUserId(Long userId, Pageable pageable);
    
    List<LogSource> findByUserIdAndType(Long userId, LogSource.SourceType type);
    
    boolean existsByUserIdAndName(Long userId, String name);
    
    @Query("SELECT s FROM LogSource s LEFT JOIN FETCH s.logEntries WHERE s.id = :id")
    Optional<LogSource> findByIdWithLogEntries(@Param("id") Long id);
    
    @Query("SELECT s FROM LogSource s LEFT JOIN FETCH s.user WHERE s.id = :id")
    Optional<LogSource> findByIdWithUser(@Param("id") Long id);
    
    @Query("SELECT s FROM LogSource s WHERE s.user.id = :userId AND LOWER(s.name) LIKE LOWER(CONCAT('%', :searchTerm, '%'))")
    Page<LogSource> searchByUserIdAndName(
        @Param("userId") Long userId, 
        @Param("searchTerm") String searchTerm, 
        Pageable pageable
    );
    
    @Query("SELECT s FROM LogSource s WHERE s.user.id = :userId AND s.isActive = :isActive")
    List<LogSource> findByUserIdAndActiveStatus(
        @Param("userId") Long userId, 
        @Param("isActive") boolean isActive
    );
}
