package com.zhfk.service;

import com.zhfk.entity.SysRolesMenu;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface SysRolesMenuService extends IService<SysRolesMenu> {
    void saveRoleMenus(Long roleId, List<Long> menuIds);
    void deleteByRoleId(Long roleId);
    List<Long> getMenuIdsByRoleId(Long roleId);
}