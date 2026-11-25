package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 系统用户实体类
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
    /** 性别: 0-未知 1-男 2-女 */
    private Integer gender;
    /** 手机号 */
    private String phone;
    /** 邮箱 */
    private String email;
    /** 状态: 0-禁用 1-正常 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /* ===== 以下为非数据库字段 ===== */

    /** 角色ID（用于前端传参） */
    private Long roleId;
    /** 角色名称（用于列表展示） */
    private String roleName;
    /** JWT令牌（登录时返回） */
    private String token;
}
