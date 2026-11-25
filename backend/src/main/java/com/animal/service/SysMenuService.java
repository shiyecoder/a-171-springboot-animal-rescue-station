package com.animal.service;

import com.animal.entity.SysMenu;

import java.util.List;

/**
 * 系统菜单服务接口
 */
public interface SysMenuService {

    /**
     * 查询所有菜单（平铺列表）
     * @return 菜单列表
     */
    List<SysMenu> findAll();

    /**
     * 查询菜单树形结构
     * @return 树形菜单列表
     */
    List<SysMenu> findMenuTree();

    /**
     * 根据角色ID查询菜单树形结构（仅可见菜单）
     * @param roleId 角色ID
     * @return 树形菜单列表
     */
    List<SysMenu> findMenuTreeByRoleId(Long roleId);

    /**
     * 根据ID查询菜单
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu findById(Long id);

    /**
     * 新增或更新菜单
     * @param menu 菜单信息
     */
    void save(SysMenu menu);

    /**
     * 根据ID删除菜单
     * @param id 菜单ID
     */
    void deleteById(Long id);
}
