package com.animal.service.impl;

import com.animal.entity.SysMenu;
import com.animal.mapper.SysMenuMapper;
import com.animal.service.SysMenuService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 系统菜单服务实现类
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Autowired
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单（平铺列表）
     */
    @Override
    public List<SysMenu> findAll() {
        return sysMenuMapper.selectAll();
    }

    /**
     * 构建菜单树形结构：parentId=0为根节点
     */
    @Override
    public List<SysMenu> findMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.selectAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID查询菜单并构建树形结构，仅包含可见菜单（visible=1）
     */
    @Override
    public List<SysMenu> findMenuTreeByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.selectByRoleId(roleId);
        List<SysMenu> visibleMenus = menus.stream()
                .filter(menu -> menu.getVisible() != null && menu.getVisible() == 1)
                .collect(Collectors.toList());
        return buildTree(visibleMenus);
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public SysMenu findById(Long id) {
        return sysMenuMapper.selectById(id);
    }

    /**
     * 新增或更新菜单
     */
    @Override
    public void save(SysMenu menu) {
        if (menu.getId() == null || menu.getId() == 0) {
            sysMenuMapper.insert(menu);
        } else {
            sysMenuMapper.update(menu);
        }
    }

    /**
     * 根据ID删除菜单
     */
    @Override
    public void deleteById(Long id) {
        sysMenuMapper.deleteById(id);
    }

    /**
     * 将平铺菜单列表构建为树形结构
     */
    private List<SysMenu> buildTree(List<SysMenu> allMenus) {
        // 筛选出根节点（parentId为null或0）
        List<SysMenu> rootMenus = allMenus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0)
                .collect(Collectors.toList());
        // 为每个根节点递归设置子节点
        for (SysMenu root : rootMenus) {
            root.setChildren(getChildren(root.getId(), allMenus));
        }
        return rootMenus;
    }

    /**
     * 递归获取子菜单
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
