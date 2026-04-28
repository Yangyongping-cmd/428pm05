package com.gym.service;

import com.gym.dto.NoticeDTO;
import com.gym.entity.Notice;
import com.gym.entity.User;
import com.gym.entity.enums.NoticeType;
import com.gym.exception.BusinessException;
import com.gym.repository.NoticeRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.List;

@Service
public class NoticeService {

    @Autowired
    private NoticeRepository noticeRepository;

    public List<Notice> getAllNotices() {
        return noticeRepository.findAll();
    }

    public List<Notice> getActiveNotices() {
        return noticeRepository.findActiveNotices(LocalDateTime.now());
    }

    public List<Notice> getNoticesByType(NoticeType type) {
        return noticeRepository.findByType(type);
    }

    public List<Notice> getTopNotices() {
        return noticeRepository.findByIsTopTrueAndIsActiveTrue();
    }

    public Notice getNoticeById(Long id) {
        return noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "公告不存在"));
    }

    @Transactional
    public Notice createNotice(User publisher, NoticeDTO noticeDTO) {
        Notice notice = new Notice();
        mapDTOToNotice(noticeDTO, notice);
        notice.setPublisher(publisher);
        notice.setIsActive(true);
        notice.setPublishTime(LocalDateTime.now());
        return noticeRepository.save(notice);
    }

    @Transactional
    public Notice updateNotice(Long id, NoticeDTO noticeDTO) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "公告不存在"));
        
        mapDTOToNotice(noticeDTO, notice);
        return noticeRepository.save(notice);
    }

    @Transactional
    public void deleteNotice(Long id) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "公告不存在"));
        noticeRepository.delete(notice);
    }

    @Transactional
    public Notice toggleTop(Long id) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "公告不存在"));
        notice.setIsTop(!notice.getIsTop());
        return noticeRepository.save(notice);
    }

    @Transactional
    public Notice toggleActive(Long id) {
        Notice notice = noticeRepository.findById(id)
                .orElseThrow(() -> new BusinessException(404, "公告不存在"));
        notice.setIsActive(!notice.getIsActive());
        return noticeRepository.save(notice);
    }

    private void mapDTOToNotice(NoticeDTO dto, Notice notice) {
        if (dto.getType() != null) {
            notice.setType(dto.getType());
        }
        if (dto.getTitle() != null) {
            notice.setTitle(dto.getTitle());
        }
        if (dto.getContent() != null) {
            notice.setContent(dto.getContent());
        }
        if (dto.getIsTop() != null) {
            notice.setIsTop(dto.getIsTop());
        }
        if (dto.getExpireTime() != null) {
            notice.setExpireTime(dto.getExpireTime());
        }
    }
}
