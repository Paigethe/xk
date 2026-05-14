package com.literature.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Pattern;
import javax.validation.constraints.Size;

/**
 * 作品审核请求 DTO
 */
@Data
public class AuditDTO {

    /**
     * 审核决定：APPROVED / REJECTED
     */
    @NotBlank(message = "审核决定不能为空")
    @Pattern(regexp = "APPROVED|REJECTED", message = "审核决定必须是 APPROVED 或 REJECTED")
    private String decision;

    /**
     * 拒绝原因（decision = REJECTED 时必填）
     */
    @Size(max = 500, message = "拒绝原因不能超过500个字符")
    private String rejectReason;
}
