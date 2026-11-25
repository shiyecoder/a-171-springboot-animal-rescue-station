package com.rescue.mapper;

import com.rescue.entity.SysMenu;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 菜单Mapper接口
 *
 * @author rescue
 */
public interface SysMenuMapper {

    /** 查询所有菜单 */
    List<SysMenu> findAll();

    /** 根据ID查询 */
    SysMenu findById(@Param("id") Long id);

    /** 新增菜单 */
    int insert(SysMenu menu);

    /** 更新菜单 */
    int update(SysMenu menu);

    /** 删除菜单 */
    int deleteById(@Param("id") Long id);

    /** 根据角色ID查询菜单列表 */
    List<SysMenu> findByRoleId(@Param("roleId") Long roleId);

    /** 查询角色对应的菜单ID列表 */
    List<Long> findMenuIdsByRoleId(@Param("roleId") Long roleId);

    /** 删除角色的所有菜单关联 */
    int deleteRoleMenuByRoleId(@Param("roleId") Long roleId);

    /** 批量插入角色菜单关联 */
    int insertRoleMenu(@Param("roleId") Long roleId, @Param("menuIds") List<Long> menuIds);

    /** 根据父ID查询子菜单数量 */
    long countByParentId(@Param("parentId") Long parentId);
}
