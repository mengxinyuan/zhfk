package com.zhfk.controller;

import com.zhfk.entity.Role;
import com.zhfk.service.RoleService;
import com.zhfk.service.SysRolesMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/role")
public class RoleController {

    @Autowired
    private RoleService roleService;

    @Autowired
    private SysRolesMenuService sysRolesMenuService;

    @GetMapping("/list")
    public List<Role> list() {
        return roleService.list();
    }

    @PostMapping("/create")
    public boolean create(@RequestBody Role role) {
        return roleService.save(role);
    }

    @PutMapping("/update")
    public boolean update(@RequestBody Role role) {
        return roleService.updateById(role);
    }

    @DeleteMapping("/delete/{id}")
    public boolean delete(@PathVariable Long id) {
        return roleService.removeById(id);
    }

    @PostMapping("/menus/{roleId}")
    public boolean saveRoleMenus(@PathVariable Long roleId, @RequestBody List<Long> menuIds) {
        sysRolesMenuService.saveRoleMenus(roleId, menuIds);
        return true;
    }

    @GetMapping("/menus/{roleId}")
    public List<Long> getRoleMenuIds(@PathVariable Long roleId) {
        return sysRolesMenuService.getMenuIdsByRoleId(roleId);
    }
}