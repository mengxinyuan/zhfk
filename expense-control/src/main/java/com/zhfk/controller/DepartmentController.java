package com.zhfk.controller;

import com.zhfk.entity.Department;
import com.zhfk.service.DepartmentService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/department")
public class DepartmentController {

    @Autowired
    private DepartmentService departmentService;

    @GetMapping("/list")
    public List<Department> list() {
        return departmentService.list();
    }

    @PostMapping("/create")
    public boolean create(@RequestBody Department department) {
        return departmentService.save(department);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Department department) {
        return departmentService.updateById(department);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return departmentService.removeById(id);
    }
}