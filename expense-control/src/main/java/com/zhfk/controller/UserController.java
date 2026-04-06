package com.zhfk.controller;

import com.zhfk.common.Result;
import com.zhfk.entity.User;
import com.zhfk.service.UserService;
import com.zhfk.utils.CryptoUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public Result<User> login(@RequestParam String username, @RequestParam String password) {
        try {
            // 解密密码
            String decryptedPassword = CryptoUtils.decrypt(password);
            User user = userService.login(username, decryptedPassword);
            if (user != null) {
                return Result.success(user);
            }
            return Result.error("用户名或密码错误");
        } catch (Exception e) {
            // 如果解密失败，可能是旧系统的明文密码，直接尝试
            User user = userService.login(username, password);
            if (user != null) {
                return Result.success(user);
            }
            return Result.error("用户名或密码错误");
        }
    }

    @GetMapping("/info")
    public User getInfo(@RequestParam String username) {
        return userService.getByUsername(username);
    }

    @PostMapping("/register")
    public boolean register(@RequestBody User user) {
        try {
            // 解密密码
            if (user.getPassword() != null) {
                user.setPassword(CryptoUtils.decrypt(user.getPassword()));
            }
        } catch (Exception e) {
            // 解密失败，使用原密码
        }
        return userService.save(user);
    }

    @GetMapping("/list")
    public java.util.List<User> list() {
        return userService.list();
    }

    @PutMapping("/update")
    public boolean update(@RequestBody User user) {
        try {
            // 解密密码
            if (user.getPassword() != null) {
                user.setPassword(CryptoUtils.decrypt(user.getPassword()));
            }
        } catch (Exception e) {
            // 解密失败，使用原密码
        }
        return userService.updateById(user);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return userService.removeById(id);
    }
}
