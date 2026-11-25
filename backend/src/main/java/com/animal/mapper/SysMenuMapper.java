package com.animal.mapper;

import com.animal.entity.SysMenu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 系统菜单Mapper接口
 */
@Mapper
public interface SysMenuMapper {

    /**
     * 查询所有菜单
     */
    List<SysMenu> selectAll();

    /**
     * 根据角色ID查询菜单列表
     */
    List<SysMenu> selectByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据ID查询菜单
     */
    SysMenu selectById(@Param("id") Long id);

    /**
     * 新增菜单
     */
    int insert(SysMenu menu);

    /**
     * 更新菜单
     */
    int update(SysMenu menu);

    /**
     * 根据ID删除菜单
     */
    int deleteById(@Param("id") Long id);

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> selectMenuIdsByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据角色ID删除角色菜单关联
     */
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);

    /**
     * 新增角色菜单关联
     */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuId") Long menuId);
}
