package com.animal.service.impl;

import com.animal.common.PageResult;
import com.animal.entity.SysRole;
import com.animal.mapper.SysMenuMapper;
import com.animal.mapper.SysRoleMapper;
import com.animal.service.SysRoleService;
import com.github.pagehelper.PageHelper;
import com.github.pagehelper.PageInfo;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 系统角色服务实现类
 */
@Service
public class SysRoleServiceImpl implements SysRoleService {

    @Autowired
    private SysRoleMapper sysRoleMapper;

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有角色
     */
    @Override
    public List<SysRole> findAll() {
        return sysRoleMapper.selectAll();
    }

    /**
     * 分页查询角色列表
     */
    @Override
    public PageResult<SysRole> findPage(Integer pageNum, Integer pageSize, String roleName) {
        PageHelper.startPage(pageNum, pageSize);
        List<SysRole> list = sysRoleMapper.selectPage(roleName);
        PageInfo<SysRole> pageInfo = new PageInfo<>(list);
        return new PageResult<>(pageInfo.getList(), pageInfo.getTotal());
    }

    /**
     * 根据ID查询角色
     */
    @Override
    public SysRole findById(Long id) {
        return sysRoleMapper.selectById(id);
    }

    /**
     * 新增或更新角色
     */
    @Override
    public void save(SysRole role) {
        if (role.getId() == null || role.getId() == 0) {
            sysRoleMapper.insert(role);
        } else {
            sysRoleMapper.update(role);
        }
    }

    /**
     * 根据ID删除角色
     */
    @Override
    public void deleteById(Long id) {
        sysRoleMapper.deleteById(id);
    }

    /**
     * 根据角色ID查询已分配的菜单ID列表
     */
    @Override
    public List<Long> findMenuIdsByRoleId(Long roleId) {
        return sysMenuMapper.selectMenuIdsByRoleId(roleId);
    }

    /**
     * 为角色分配菜单：先删除原有关联，再批量新增
     */
    @Override
    public void assignMenus(Long roleId, List<Long> menuIds) {
        sysMenuMapper.deleteRoleMenuByRoleId(roleId);
        if (menuIds != null && !menuIds.isEmpty()) {
            for (Long menuId : menuIds) {
                sysMenuMapper.insertRoleMenu(roleId, menuId);
            }
        }
    }
}
