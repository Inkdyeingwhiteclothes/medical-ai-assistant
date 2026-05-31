package com.medical.chat.controller;

import com.medical.chat.dto.PromptConfigDTO;
import com.medical.chat.service.PromptConfigService;
import com.medical.common.result.Result;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/admin/prompt")
@RequiredArgsConstructor
public class AdminPromptController {

    private final PromptConfigService promptConfigService;

    @GetMapping
    public Result<PromptConfigDTO> getPromptConfig(@RequestHeader("X-User-Role") String role) {
        try {
            requireAdmin(role);
            return Result.success(promptConfigService.getConfig());
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping
    public Result<PromptConfigDTO> updatePromptConfig(
            @RequestHeader("X-User-Role") String role,
            @RequestBody PromptConfigDTO promptConfigDTO
    ) {
        try {
            requireAdmin(role);
            return Result.success("保存成功", promptConfigService.updateConfig(promptConfigDTO));
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    private void requireAdmin(String role) {
        if (!"ADMIN".equals(role)) {
            throw new RuntimeException("无权限：仅管理员可执行该操作");
        }
    }
}
