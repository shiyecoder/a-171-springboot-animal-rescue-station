package com.animal.service;

import com.animal.common.PageResult;
import com.animal.entity.SysRole;

import java.util.List;

/**
 * 系统角色服务接口
 */
public interface SysRoleService {

    /**
     * 查询所有角色
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 分页查询角色列表
     * @param pageNum 页码
     * @param pageSize 每页条数
     * @param roleName 角色名称（模糊查询）
     * @return 分页结果
     */
    PageResult<SysRole> findPage(Integer pageNum, Integer pageSize, String roleName);

    /**
     * 根据ID查询角色
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Long id);

    /**
     * 新增或更新角色
     * @param role 角色信息
     */
    void save(SysRole role);

    /**
     * 根据ID删除角色
     * @param id 角色ID
     */
    void deleteById(Long id);

    /**
     * 根据角色ID查询已分配的菜单ID列表
     * @param roleId 角色ID
     * @return 菜单ID列表
     */
    List<Long> findMenuIdsByRoleId(Long roleId);

    /**
     * 为角色分配菜单
     * @param roleId 角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenus(Long roleId, List<Long> menuIds);
}
