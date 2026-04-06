package com.zhfk.service.impl;

import com.zhfk.entity.SysRolesMenu;
import com.zhfk.mapper.SysRolesMenuMapper;
import com.zhfk.service.SysRolesMenuService;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.ArrayList;
import java.util.Date;
import java.util.stream.Collectors;

@Service
public class SysRolesMenuServiceImpl extends ServiceImpl<SysRolesMenuMapper, SysRolesMenu> implements SysRolesMenuService {

    @Override
    @Transactional
    public void saveRoleMenus(Long roleId, List<Long> menuIds) {
        deleteByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            List<SysRolesMenu> rolesMenus = new ArrayList<>();
            for (Long menuId : menuIds) {
                SysRolesMenu rm = new SysRolesMenu();
                rm.setRoleId(roleId);
                rm.setMenuId(menuId);
                rm.setCreateDate(new Date());
                rolesMenus.add(rm);
            }
            saveBatch(rolesMenus);
        }
    }

    @Override
    public void deleteByRoleId(Long roleId) {
        QueryWrapper<SysRolesMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("role_id", roleId);
        baseMapper.delete(wrapper);
    }

    @Override
    public List<Long> getMenuIdsByRoleId(Long roleId) {
        QueryWrapper<SysRolesMenu> wrapper = new QueryWrapper<>();
        wrapper.eq("role_id", roleId);
        List<SysRolesMenu> list = baseMapper.selectList(wrapper);
        return list.stream().map(SysRolesMenu::getMenuId).collect(Collectors.toList());
    }
}