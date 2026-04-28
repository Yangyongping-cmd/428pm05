package com.gym.repository;

import com.gym.entity.Notice;
import com.gym.entity.enums.NoticeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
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
}
