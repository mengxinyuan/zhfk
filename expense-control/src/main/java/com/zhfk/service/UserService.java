package com.zhfk.service;

import com.zhfk.entity.User;
import com.baomidou.mybatisplus.extension.service.IService;

public interface UserService extends IService<User> {
    User login(String username, String password);
    User getByUsername(String username);
}