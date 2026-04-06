package com.zhfk.config;

import com.zhfk.entity.User;
import com.zhfk.mapper.UserMapper;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Component;

@Component
public class PasswordInitializer implements CommandLineRunner {

    @Autowired
    private UserMapper userMapper;

    private final BCryptPasswordEncoder passwordEncoder = new BCryptPasswordEncoder();

    @Override
    public void run(String... args) {
        System.out.println("========== 生成BCrypt密码 ==========");
        String password = "admin123";
        String encoded = passwordEncoder.encode(password);
        System.out.println("密码: " + password);
        System.out.println("BCrypt密文: " + encoded);
        System.out.println("密文长度: " + encoded.length());

        // 验证
        boolean matches = passwordEncoder.matches(password, encoded);
        System.out.println("验证结果: " + matches);
        System.out.println("===================================");

        // 更新数据库中的密码
        User admin = userMapper.selectOne(new QueryWrapper<User>().eq("username", "admin"));
        if (admin != null) {
            admin.setPassword(encoded);
            userMapper.updateById(admin);
            System.out.println("已更新admin用户密码");
        }

        // 更新其他用户
        String[] usernames = {"finance_manager", "tech_manager", "employee01", "employee02"};
        for (String username : usernames) {
            User user = userMapper.selectOne(new QueryWrapper<User>().eq("username", username));
            if (user != null) {
                user.setPassword(encoded);
                userMapper.updateById(user);
                System.out.println("已更新" + username + "用户密码");
            }
        }
    }
}
