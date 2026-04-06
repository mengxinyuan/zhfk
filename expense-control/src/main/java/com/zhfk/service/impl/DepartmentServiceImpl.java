package com.zhfk.service.impl;

import com.zhfk.entity.Department;
import com.zhfk.mapper.DepartmentMapper;
import com.zhfk.service.DepartmentService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

@Service
public class DepartmentServiceImpl extends ServiceImpl<DepartmentMapper, Department> implements DepartmentService {
}