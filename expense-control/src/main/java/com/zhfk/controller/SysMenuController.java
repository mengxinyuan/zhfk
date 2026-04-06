package com.zhfk.controller;

import com.zhfk.entity.SysMenu;
import com.zhfk.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/menu")
public class SysMenuController {

    @Autowired
    private SysMenuService sysMenuService;

    @GetMapping("/list")
    public List<SysMenu> list() {
        return sysMenuService.list();
    }

    @GetMapping("/tree")
    public List<SysMenu> tree() {
        return sysMenuService.getMenuTree();
    }

    @GetMapping("/role/{roleId}")
    public List<SysMenu> getByRoleId(@PathVariable Long roleId) {
        return sysMenuService.getMenusByRoleId(roleId);
    }

    @GetMapping("/roleIds/{roleId}")
    public List<Long> getMenuIdsByRoleId(@PathVariable Long roleId) {
        return sysMenuService.getMenuIdsByRoleId(roleId);
    }

    @PostMapping("/create")
    public boolean create(@RequestBody SysMenu menu) {
        return sysMenuService.save(menu);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody SysMenu menu) {
        return sysMenuService.updateById(menu);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return sysMenuService.removeById(id);
    }
}