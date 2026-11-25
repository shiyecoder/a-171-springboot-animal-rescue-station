package com.rescue.service.impl;

import com.rescue.common.PageResult;
import com.rescue.entity.SysRole;
import com.rescue.mapper.SysMenuMapper;
import com.rescue.mapper.SysRoleMapper;
import com.rescue.service.SysRoleService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.Date;
import java.util.List;

/**
 * 角色服务实现类
 * 实现角色的增删改查及菜单分配业务逻辑
 *
 * @author rescue
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Resource
    private SysRoleMapper sysRoleMapper;

    @Resource
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有角色
     */
    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.findAll();
    }

    /**
     * 分页查询角色列表
     */
    @Override
    public PageResult<SysRole> findList(String roleName, String roleKey, Integer status, int pageNum, int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<SysRole> list = sysRoleMapper.findList(roleName, roleKey, status, offset, pageSize);
        long total = sysRoleMapper.countList(roleName, roleKey, status);
        return PageResult.of(list, total, pageNum, pageSize);
    }

    /**
     * 根据ID查询角色（含菜单ID列表）
     */
    @Override
    public SysRole findById(Long id) {
        SysRole role = sysRoleMapper.findById(id);
        if (role != null) {
            // 查询该角色关联的菜单ID列表
            List<Long> menuIds = sysMenuMapper.findMenuIdsByRoleId(id);
            role.setMenuIds(menuIds);
        }
        return role;
    }

    /**
     * 保存角色（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(SysRole role) {
        if (role.getId() == null) {
            // 新增角色
            role.setCreateTime(new Date());
            sysRoleMapper.insert(role);
        } else {
            // 更新角色
            sysRoleMapper.update(role);
        }
    }

    /**
     * 删除角色
     * 同时删除角色菜单关联关系
     */
    @Override
    public void delete(Long id) {
        // 删除角色菜单关联
        sysMenuMapper.deleteRoleMenuByRoleId(id);
        // 删除角色
        sysRoleMapper.deleteById(id);
    }

    /**
     * 给角色分配菜单
     * 先删除旧的关联关系，再批量插入新的关联
     */
    @Override
    public void assignMenu(Long roleId, List<Long> menuIds) {
        // 删除旧的角色菜单关联
        sysMenuMapper.deleteRoleMenuByRoleId(roleId);
        // 批量插入新的角色菜单关联
        if (menuIds != null && !menuIds.isEmpty()) {
            sysMenuMapper.insertRoleMenu(roleId, menuIds);
        }
    }
}
