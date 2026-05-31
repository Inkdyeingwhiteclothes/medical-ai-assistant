package com.medical.user.config;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.medical.user.entity.User;
import com.medical.user.mapper.UserMapper;
import com.medical.user.util.BCryptUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

/**
 * 数据初始化器
 * 在应用启动时创建默认用户
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataInitializer implements CommandLineRunner {

    private final UserMapper userMapper;
    private final BCryptUtil bcryptUtil;

    @Override
    public void run(String... args) {
        initDefaultUsers();
    }

    /**
     * 初始化默认用户
     */
    private void initDefaultUsers() {
        // 创建默认管理员
        createUserIfNotExists("admin", "admin123", "admin@medical.com", "ADMIN");
        
        // 创建默认普通用户
        createUserIfNotExists("user", "user123", "user@medical.com", "USER");
        
        log.info("数据初始化完成");
    }

    /**
     * 如果用户不存在则创建
     */
    private void createUserIfNotExists(String username, String password, String email, String role) {
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(User::getUsername, username);
        User existUser = userMapper.selectOne(queryWrapper);

        if (existUser == null) {
            User user = new User();
            user.setUsername(username);
            user.setPassword(bcryptUtil.encode(password));
            user.setEmail(email);
            user.setRole(role);
            userMapper.insert(user);
            log.info("创建默认用户: {} ({})", username, role);
        } else {
            log.info("用户已存在: {}", username);
        }
    }
}
