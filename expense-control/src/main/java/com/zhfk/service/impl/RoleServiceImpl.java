package com.zhfk.service.impl;

import com.zhfk.entity.Role;
import com.zhfk.mapper.RoleMapper;
import com.zhfk.service.RoleService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class RoleServiceImpl extends ServiceImpl<RoleMapper, Role> implements RoleService {
}