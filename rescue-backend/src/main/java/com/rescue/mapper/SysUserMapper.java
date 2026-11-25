package com.rescue.mapper;

import com.rescue.entity.SysUser;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 系统用户Mapper接口
 *
 * @author rescue
 */
public interface SysUserMapper {

    /** 根据用户名查询用户 */
    SysUser findByUsername(@Param("username") String username);

    /** 根据ID查询用户 */
    SysUser findById(@Param("id") Long id);

    /** 分页查询用户列表 */
    List<SysUser> findList(@Param("username") String username, @Param("nickname") String nickname,
                           @Param("status") Integer status, @Param("roleId") Long roleId,
                           @Param("offset") int offset, @Param("limit") int limit);

    /** 查询用户总数 */
    long countList(@Param("username") String username, @Param("nickname") String nickname,
                   @Param("status") Integer status, @Param("roleId") Long roleId);

    /** 新增用户 */
    int insert(SysUser user);

    /** 更新用户 */
    int update(SysUser user);

    /** 删除用户 */
    int deleteById(@Param("id") Long id);

    /** 查询所有用户数量 */
    long countAll();
}
