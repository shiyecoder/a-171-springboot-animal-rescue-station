package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;
import java.util.List;

/**
 * 系统用户实体类
 *
 * @author rescue
 */
@Data
public class SysUser {
    /** 用户ID */
    private Long id;
    /** 用户名 */
    private String username;
    /** 密码 */
    private String password;
    /** 昵称 */
    private String nickname;
    /** 头像路径 */
    private String avatar;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 性别（0女 1男） */
    private Integer gender;
    /** 状态（0禁用 1启用） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 角色ID（用于分配角色） */
    private Long roleId;
    /** 角色名称（列表展示用） */
    private String roleName;
    /** 角色标识 */
    private String roleKey;
    /** 菜单权限列表 */
    private List<SysMenu> menus;
    /** Token */
    private String token;
}
