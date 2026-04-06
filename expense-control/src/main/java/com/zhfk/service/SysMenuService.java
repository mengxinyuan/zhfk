package com.zhfk.service;

import com.zhfk.entity.SysMenu;
import com.baomidou.mybatisplus.extension.service.IService;
import java.util.List;

public interface SysMenuService extends IService<SysMenu> {
    List<SysMenu> getMenuTree();
    List<SysMenu> getMenusByRoleId(Long roleId);
    List<Long> getMenuIdsByRoleId(Long roleId);
}