package com.rescue.service.impl;

import com.rescue.entity.SysMenu;
import com.rescue.mapper.SysMenuMapper;
import com.rescue.service.SysMenuService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 菜单服务实现类
 * 实现菜单的增删改查及树形结构构建业务逻辑
 *
 * @author rescue
 */
@Service
public class SysMenuServiceImpl implements SysMenuService {

    @Resource
    private SysMenuMapper sysMenuMapper;

    /**
     * 查询所有菜单（树形结构）
     * 从数据库获取平铺列表后，构建为树形结构返回
     */
    @Override
    public List<SysMenu> findAll() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据ID查询菜单
     */
    @Override
    public SysMenu findById(Long id) {
        return sysMenuMapper.findById(id);
    }

    /**
     * 保存菜单（新增或更新）
     * 如果ID为空则新增，否则更新
     */
    @Override
    public void save(SysMenu menu) {
        if (menu.getId() == null) {
            // 新增菜单
            menu.setCreateTime(new Date());
            sysMenuMapper.insert(menu);
        } else {
            // 更新菜单
            sysMenuMapper.update(menu);
        }
    }

    /**
     * 删除菜单
     * 先检查是否有子菜单，如果有则不允许删除
     */
    @Override
    public void delete(Long id) {
        // 检查是否有子菜单
        long childCount = sysMenuMapper.countByParentId(id);
        if (childCount > 0) {
            throw new RuntimeException("该菜单下有子菜单，不能直接删除");
        }
        sysMenuMapper.deleteById(id);
    }

    /**
     * 获取完整菜单树（用于角色分配菜单时展示）
     * 查询所有菜单并构建为树形结构
     */
    @Override
    public List<SysMenu> findMenuTree() {
        List<SysMenu> allMenus = sysMenuMapper.findAll();
        return buildTree(allMenus);
    }

    /**
     * 根据角色ID获取菜单树
     * 查询指定角色拥有的菜单并构建为树形结构
     */
    @Override
    public List<SysMenu> findMenusByRoleId(Long roleId) {
        List<SysMenu> menus = sysMenuMapper.findByRoleId(roleId);
        return buildTree(menus);
    }

    /**
     * 将平铺的菜单列表构建为树形结构
     * 算法：先找出所有顶级菜单（parentId为0或null），然后递归设置子菜单
     *
     * @param menus 平铺的菜单列表
     * @return 树形结构的菜单列表
     */
    private List<SysMenu> buildTree(List<SysMenu> menus) {
        // 筛选出顶级菜单（parentId为0或null的菜单）
        List<SysMenu> rootMenus = menus.stream()
                .filter(menu -> menu.getParentId() == null || menu.getParentId() == 0L)
                .collect(Collectors.toList());
        // 递归设置子菜单
        for (SysMenu rootMenu : rootMenus) {
            rootMenu.setChildren(getChildren(rootMenu.getId(), menus));
        }
        return rootMenus;
    }

    /**
     * 递归获取子菜单列表
     *
     * @param parentId 父菜单ID
     * @param allMenus 所有菜单列表
     * @return 子菜单列表
     */
    private List<SysMenu> getChildren(Long parentId, List<SysMenu> allMenus) {
        List<SysMenu> children = allMenus.stream()
                .filter(menu -> parentId.equals(menu.getParentId()))
                .collect(Collectors.toList());
        // 递归设置每个子菜单的子菜单
        for (SysMenu child : children) {
            child.setChildren(getChildren(child.getId(), allMenus));
        }
        return children;
    }
}
