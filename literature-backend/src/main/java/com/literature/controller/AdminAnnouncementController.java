package com.literature.controller;

import com.literature.common.Result;
import com.literature.common.annotation.AdminOnly;
import com.literature.dto.AnnouncementDTO;
import com.literature.service.AdminAnnouncementService;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Map;

/**
 * 管理后台 - 系统公告
 */
@RestController
@RequestMapping("/admin/announcements")
@RequiredArgsConstructor
@AdminOnly
public class AdminAnnouncementController {

    private final AdminAnnouncementService adminAnnouncementService;

    /**
     * 发布系统公告
     */
    @PostMapping
    public Result<Map<String, Integer>> publish(@Validated @RequestBody AnnouncementDTO dto,
                                                HttpServletRequest request) {
        Long senderId = (Long) request.getAttribute("userId");
        int count = adminAnnouncementService.publish(dto, senderId);
        return Result.success(Map.of("sentCount", count));
    }
}
