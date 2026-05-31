package com.medical.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.user.dto.LoginDTO;
import com.medical.user.dto.RegisterDTO;
import com.medical.user.entity.User;
import com.medical.user.mapper.UserMapper;
import com.medical.user.service.UserService;
import com.medical.user.util.BCryptUtil;
import com.medical.user.util.JwtUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final BCryptUtil bcryptUtil;
    private final JwtUtil jwtUtil;

    @Override
    public void register(RegisterDTO registerDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, registerDTO.getUsername());
        User existUser = userMapper.selectOne(queryWrapper);
        if (existUser != null) {
            throw new RuntimeException("用户名已存在");
        }

        User user = new User();
        user.setUsername(registerDTO.getUsername());
        user.setPassword(bcryptUtil.encode(registerDTO.getPassword()));
        user.setEmail(registerDTO.getEmail());
        user.setRole("USER");

        userMapper.insert(user);
    }

    @Override
    public String login(LoginDTO loginDTO) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, loginDTO.getUsername());
        User user = userMapper.selectOne(queryWrapper);

        if (user == null) {
            throw new RuntimeException("用户名或密码错误");
        }

        if (!bcryptUtil.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String requestedRole = normalizeRole(loginDTO.getRole());
        String dbRole = normalizeRole(user.getRole());
        if (!dbRole.equals(requestedRole)) {
            throw new RuntimeException("登录身份与账号权限不匹配");
        }

        return jwtUtil.generateToken(user.getUsername(), dbRole, user.getId());
    }

    private String normalizeRole(String role) {
        if (role == null) {
            return "USER";
        }
        String r = role.trim().toUpperCase();
        if (!"USER".equals(r) && !"ADMIN".equals(r)) {
            throw new RuntimeException("非法登录身份");
        }
        return r;
    }
}
