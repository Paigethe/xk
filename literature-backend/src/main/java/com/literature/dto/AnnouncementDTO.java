package com.literature.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.util.List;

/**
 * 系统公告请求 DTO
 */
@Data
public class AnnouncementDTO {

    @NotBlank(message = "公告标题不能为空")
    @Size(max = 200, message = "标题不能超过200个字符")
    private String title;

    @NotBlank(message = "公告内容不能为空")
    @Size(max = 2000, message = "内容不能超过2000个字符")
    private String content;

    /**
     * 接收者 ID 列表；为空则表示群发给所有用户
     */
    private List<Long> receiverIds;
}
