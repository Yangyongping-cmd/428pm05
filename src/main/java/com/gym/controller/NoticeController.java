package com.gym.controller;

import com.gym.annotation.OperationLog;
import com.gym.common.Result;
import com.gym.dto.NoticeDTO;
import com.gym.entity.Notice;
import com.gym.entity.User;
import com.gym.entity.enums.NoticeType;
import com.gym.service.NoticeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/notices")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    @GetMapping("/active")
    public Result<List<Notice>> getActiveNotices() {
        List<Notice> notices = noticeService.getActiveNotices();
        return Result.success(notices);
    }

    @GetMapping("/top")
    public Result<List<Notice>> getTopNotices() {
        List<Notice> notices = noticeService.getTopNotices();
        return Result.success(notices);
    }

    @GetMapping("/{id}")
    public Result<Notice> getNoticeById(@PathVariable Long id) {
        Notice notice = noticeService.getNoticeById(id);
        return Result.success(notice);
    }

    @GetMapping("/type/{type}")
    public Result<List<Notice>> getNoticesByType(@PathVariable NoticeType type) {
        List<Notice> notices = noticeService.getNoticesByType(type);
        return Result.success(notices);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public Result<List<Notice>> getAllNotices() {
        List<Notice> notices = noticeService.getAllNotices();
        return Result.success(notices);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    @OperationLog(module = "公告管理", operationType = "创建", description = "发布公告")
    public Result<Notice> createNotice(@Validated @RequestBody NoticeDTO noticeDTO) {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.getPrincipal() instanceof User) {
            User user = (User) authentication.getPrincipal();
            Notice notice = noticeService.createNotice(user, noticeDTO);
            return Result.success("发布成功", notice);
        }
        return Result.error(401, "未登录");
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    @OperationLog(module = "公告管理", operationType = "修改", description = "修改公告")
    public Result<Notice> updateNotice(@PathVariable Long id, @Validated @RequestBody NoticeDTO noticeDTO) {
        Notice notice = noticeService.updateNotice(id, noticeDTO);
        return Result.success("修改成功", notice);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    @OperationLog(module = "公告管理", operationType = "删除", description = "删除公告")
    public Result<Void> deleteNotice(@PathVariable Long id) {
        noticeService.deleteNotice(id);
        return Result.success();
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/toggle-top")
    @OperationLog(module = "公告管理", operationType = "修改", description = "切换公告置顶状态")
    public Result<Notice> toggleTop(@PathVariable Long id) {
        Notice notice = noticeService.toggleTop(id);
        return Result.success(notice);
    }

    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}/toggle-active")
    @OperationLog(module = "公告管理", operationType = "修改", description = "切换公告启用状态")
    public Result<Notice> toggleActive(@PathVariable Long id) {
        Notice notice = noticeService.toggleActive(id);
        return Result.success(notice);
    }
}
