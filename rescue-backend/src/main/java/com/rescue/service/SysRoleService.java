package com.rescue.service;

import com.rescue.common.PageResult;
import com.rescue.entity.SysRole;

import java.util.List;

/**
 * 角色服务接口
 * 提供角色的增删改查及菜单分配功能
 *
 * @author rescue
 */
public interface SysRoleService {

    /**
     * 查询所有角色
     *
     * @return 角色列表
     */
    List<SysRole> findAll();

    /**
     * 分页查询角色列表
     *
     * @param roleName 角色名称（模糊查询）
     * @param status   状态
     * @param pageNum  页码
     * @param pageSize 每页条数
     * @return 分页结果
     */
    PageResult<SysRole> findList(String roleName, String roleKey, Integer status, int pageNum, int pageSize);

    /**
     * 根据ID查询角色（含菜单ID列表）
     *
     * @param id 角色ID
     * @return 角色信息
     */
    SysRole findById(Long id);

    /**
     * 保存角色（新增或更新）
     *
     * @param role 角色信息
     */
    void save(SysRole role);

    /**
     * 删除角色
     *
     * @param id 角色ID
     */
    void delete(Long id);

    /**
     * 给角色分配菜单
     *
     * @param roleId  角色ID
     * @param menuIds 菜单ID列表
     */
    void assignMenu(Long roleId, List<Long> menuIds);
}
