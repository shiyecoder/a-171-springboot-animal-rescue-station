package com.rescue.service;

import com.rescue.entity.SysMenu;

import java.util.List;

/**
 * 菜单服务接口
 * 提供菜单的增删改查及树形结构构建功能
 *
 * @author rescue
 */
public interface SysMenuService {

    /**
     * 查询所有菜单（树形结构）
     *
     * @return 菜单树
     */
    List<SysMenu> findAll();

    /**
     * 根据ID查询菜单
     *
     * @param id 菜单ID
     * @return 菜单信息
     */
    SysMenu findById(Long id);

    /**
     * 保存菜单（新增或更新）
     *
     * @param menu 菜单信息
     */
    void save(SysMenu menu);

    /**
     * 删除菜单（需检查是否有子菜单）
     *
     * @param id 菜单ID
     */
    void delete(Long id);

    /**
     * 获取完整菜单树（用于角色分配菜单时展示）
     *
     * @return 菜单树
     */
    List<SysMenu> findMenuTree();

    /**
     * 根据角色ID获取菜单树
     *
     * @param roleId 角色ID
     * @return 菜单树
     */
    List<SysMenu> findMenusByRoleId(Long roleId);
}
