package com.zhfk.service.impl;

import com.zhfk.entity.SysMenu;
import com.zhfk.entity.SysRolesMenu;
import com.zhfk.mapper.SysMenuMapper;
import com.zhfk.mapper.SysRolesMenuMapper;
import com.zhfk.service.SysMenuService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.ArrayList;
import java.util.stream.Collectors;

@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    @Autowired
    private SysRolesMenuMapper sysRolesMenuMapper;

    @Override
    public List<SysMenu> getMenuTree() {
        List<SysMenu> allMenus = baseMapper.selectList(null);
        return buildMenuTree(allMenus, 0L);
    }

    private List<SysMenu> buildMenuTree(List<SysMenu> menus, Long parentId) {
        List<SysMenu> tree = new ArrayList<>();
        for (SysMenu menu : menus) {
            if (parentId.equals(menu.getParentId())) {
                tree.add(menu);
            }
        }
        return tree;
    }

    @Override
    public List<SysMenu> getMenusByRoleId(Long roleId) {
        List<Long> menuIds = getMenuIdsByRoleId(roleId);
        if (menuIds.isEmpty()) {
            return new ArrayList<>();
        }
        return baseMapper.selectBatchIds(menuIds);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        QueryWrapper<SysRolesMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("role_id", roleId);
        List<SysRolesMenu> list = sysRolesMenuMapper.selectList(wrapper);
        return list.stream().map(SysRolesMenu::getMenuId).collect(Collectors.toList());
    }
}