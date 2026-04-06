package com.zhfk.service.impl;

import com.zhfk.entity.User;
import com.zhfk.mapper.UserMapper;
import com.zhfk.service.UserService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private static final Logger logger = LoggerFactory.getLogger(UserServiceImpl.class);
    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public User login(String username, String password) {
        logger.info("登录请求 - 用户名: {}", username);
        logger.info("登录请求 - 输入密码: {}", password);
        
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        User user = baseMapper.selectOne(wrapper);
        
        if (user == null) {
            logger.warn("用户不存在: {}", username);
            return null;
        }
        
        logger.info("数据库用户: {}", user.getUsername());
        logger.info("数据库密码: {}", user.getPassword());
        logger.info("数据库密码长度: {}", user.getPassword().length());
        
        boolean matches = passwordEncoder.matches(password, user.getPassword());
        logger.info("密码验证结果: {}", matches);
        
        if (matches) {
            return user;
        }
        return null;
    }

    @Override
    public User getByUsername(String username) {
        QueryWrapper<User> wrapper = new QueryWrapper<>();
        wrapper.eq("username", username);
        return baseMapper.selectOne(wrapper);
    }
}
