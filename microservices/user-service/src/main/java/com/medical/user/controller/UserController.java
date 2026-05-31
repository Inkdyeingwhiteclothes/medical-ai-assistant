package com.medical.user.controller;

import com.medical.common.result.Result;
import com.medical.user.dto.LoginDTO;
import com.medical.user.dto.RegisterDTO;
import com.medical.user.service.UserService;
import com.medical.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/user")
@RequiredArgsConstructor
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    @PostMapping("/register")
    public Result<Map<String, String>> register(@Validated @RequestBody RegisterDTO registerDTO) {
        try {
            userService.register(registerDTO);
            Map<String, String> data = new HashMap<>();
            data.put("message", "注册成功");
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/login")
    public Result<Map<String, String>> login(@Validated @RequestBody LoginDTO loginDTO) {
        try {
            String token = userService.login(loginDTO);
            Map<String, String> data = new HashMap<>();
            data.put("token", token);
            data.put("username", loginDTO.getUsername());
            data.put("role", jwtUtil.getRoleFromToken(token));
            data.put("userId", jwtUtil.getUserIdFromToken(token));
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping("/refresh-token")
    public Result<Map<String, String>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.error("无效的Token");
            }
            
            String oldToken = authHeader.substring(7);
            
            // 验证旧token
            if (!jwtUtil.validateToken(oldToken)) {
                return Result.error("Token已过期或无效");
            }
            
            // 生成新token
            String username = jwtUtil.getUsernameFromToken(oldToken);
            String role = jwtUtil.getRoleFromToken(oldToken);
            String userId = jwtUtil.getUserIdFromToken(oldToken);
            
            String newToken = jwtUtil.generateToken(username, role, 
                userId != null ? Long.parseLong(userId) : null);
            
            Map<String, String> data = new HashMap<>();
            data.put("token", newToken);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error("Token刷新失败: " + e.getMessage());
        }
    }

    @GetMapping("/validate-token")
    public Result<Boolean> validateToken(@RequestHeader("Authorization") String authHeader) {
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                return Result.success(false);
            }
            
            String token = authHeader.substring(7);
            Boolean isValid = jwtUtil.validateToken(token);
            return Result.success(isValid);
        } catch (Exception e) {
            return Result.success(false);
        }
    }
}
