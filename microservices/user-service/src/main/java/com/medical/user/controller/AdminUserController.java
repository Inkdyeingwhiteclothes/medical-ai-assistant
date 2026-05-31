package com.medical.user.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.medical.common.result.Result;
import com.medical.user.dto.AdminUserUpsertDTO;
import com.medical.user.entity.User;
import com.medical.user.mapper.UserMapper;
import com.medical.user.util.BCryptUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/admin/user")
@RequiredArgsConstructor
public class AdminUserController {

    private final UserMapper userMapper;
    private final BCryptUtil bcryptUtil;

    private void requireAdmin(String role) {
        if (role == null || !"ADMIN".equals(role)) {
            throw new RuntimeException("无权限：仅管理员可执行该操作");
        }
    }

    private String normalizeRole(String role) {
        if (role == null) {
            throw new RuntimeException("角色不能为空");
        }
        String normalizedRole = role.trim().toUpperCase();
        if (!"USER".equals(normalizedRole) && !"ADMIN".equals(normalizedRole)) {
            throw new RuntimeException("非法角色");
        }
        return normalizedRole;
    }

    @GetMapping
    public Result<Map<String, Object>> listUsers(
            @RequestHeader("X-User-Role") String role,
            @RequestParam(defaultValue = "1") Long current,
            @RequestParam(defaultValue = "10") Long size,
            @RequestParam(required = false) String username
    ) {
        try {
            requireAdmin(role);

            long pageCurrent = current == null || current < 1 ? 1 : current;
            long pageSize = size == null || size < 1 ? 10 : size;
            String usernameKeyword = username == null ? "" : username.trim();

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.like(!usernameKeyword.isEmpty(), User::getUsername, usernameKeyword);
            queryWrapper.orderByDesc(User::getCreateTime);
            queryWrapper.orderByDesc(User::getId);

            Page<User> page = userMapper.selectPage(new Page<>(pageCurrent, pageSize), queryWrapper);

            List<Map<String, Object>> records = page.getRecords().stream().map(user -> {
                Map<String, Object> item = new HashMap<>();
                item.put("username", user.getUsername());
                item.put("email", user.getEmail());
                item.put("role", user.getRole());
                LocalDateTime createTime = user.getCreateTime();
                item.put("createTime", createTime != null ? createTime.toString() : null);
                return item;
            }).collect(Collectors.toList());

            Map<String, Object> data = new HashMap<>();
            data.put("records", records);
            data.put("total", page.getTotal());
            data.put("current", page.getCurrent());
            data.put("size", page.getSize());
            data.put("pages", page.getPages());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PostMapping
    public Result<Map<String, String>> createUser(
            @RequestHeader("X-User-Role") String role,
            @Validated @RequestBody AdminUserUpsertDTO dto
    ) {
        try {
            requireAdmin(role);

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, dto.getUsername());
            if (userMapper.selectOne(queryWrapper) != null) {
                return Result.error("用户名已存在");
            }

            User user = new User();
            user.setUsername(dto.getUsername());
            user.setPassword(bcryptUtil.encode(dto.getPassword()));
            user.setEmail(dto.getEmail());
            user.setRole(normalizeRole(dto.getRole()));
            userMapper.insert(user);

            Map<String, String> data = new HashMap<>();
            data.put("message", "创建成功");
            data.put("username", user.getUsername());
            data.put("role", user.getRole());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @DeleteMapping("/{username}")
    public Result<Map<String, String>> deleteUser(
            @RequestHeader("X-User-Role") String role,
            @RequestHeader("X-Username") String operator,
            @PathVariable String username
    ) {
        try {
            requireAdmin(role);

            if (operator != null && operator.equals(username)) {
                return Result.error("不允许删除当前登录的管理员账号");
            }

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, username);
            User existingUser = userMapper.selectOne(queryWrapper);
            if (existingUser == null) {
                return Result.error("用户不存在");
            }

            userMapper.delete(queryWrapper);
            Map<String, String> data = new HashMap<>();
            data.put("message", "删除成功");
            data.put("username", username);
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }

    @PutMapping("/{username}")
    public Result<Map<String, String>> updateUser(
            @RequestHeader("X-User-Role") String role,
            @PathVariable String username,
            @RequestBody AdminUserUpsertDTO dto
    ) {
        try {
            requireAdmin(role);

            LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(User::getUsername, username);
            User existingUser = userMapper.selectOne(queryWrapper);
            if (existingUser == null) {
                return Result.error("用户不存在");
            }

            if (dto.getPassword() != null && !dto.getPassword().trim().isEmpty()) {
                existingUser.setPassword(bcryptUtil.encode(dto.getPassword()));
            }
            if (dto.getRole() != null && !dto.getRole().trim().isEmpty()) {
                existingUser.setRole(normalizeRole(dto.getRole()));
            }
            if (dto.getEmail() != null) {
                existingUser.setEmail(dto.getEmail());
            }
            userMapper.updateById(existingUser);

            Map<String, String> data = new HashMap<>();
            data.put("message", "更新成功");
            data.put("username", existingUser.getUsername());
            data.put("role", existingUser.getRole());
            return Result.success(data);
        } catch (Exception e) {
            return Result.error(e.getMessage());
        }
    }
}
