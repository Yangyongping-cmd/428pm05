package com.gym.repository;

import com.gym.entity.Notice;
import com.gym.entity.enums.NoticeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface NoticeRepository extends JpaRepository<Notice, Long> {
    List<Notice> findByType(NoticeType type);
    List<Notice> findByIsActiveTrue();
    List<Notice> findByIsTopTrueAndIsActiveTrue();
    List<Notice> findByPublisherId(Long publisherId);
    
    @Query("SELECT n FROM Notice n WHERE n.isActive = true AND " +
           "(n.expireTime IS NULL OR n.expireTime > :currentTime) " +
           "ORDER BY n.isTop DESC, n.publishTime DESC")
    List<Notice> findActiveNotices(LocalDateTime currentTime);
    
    Page<Notice> findAll(Pageable pageable);
    Page<Notice> findByType(NoticeType type, Pageable pageable);
    Page<Notice> findByIsActiveTrue(Pageable pageable);
    Page<Notice> findByPublisherId(Long publisherId, Pageable pageable);
    
    @Query("SELECT n FROM Notice n WHERE " +
           "(:title IS NULL OR n.title LIKE %:title%) AND " +
           "(:type IS NULL OR n.type = :type) AND " +
           "(:isActive IS NULL OR n.isActive = :isActive)")
    Page<Notice> findByConditions(@Param("title") String title,
                                   @Param("type") NoticeType type,
                                   @Param("isActive") Boolean isActive,
                                   Pageable pageable);
    
    @Query("SELECT n FROM Notice n WHERE n.isActive = true AND " +
           "(n.expireTime IS NULL OR n.expireTime > :currentTime)")
    Page<Notice> findActiveNotices(LocalDateTime currentTime, Pageable pageable);
}
