package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 志愿者申请实体类
 */
@Data
public class VolunteerApply {
    /** 申请ID */
    private Long id;
    /** 申请人ID */
    private Long userId;
    /** 真实姓名 */
    private String realName;
    /** 联系电话 */
    private String phone;
    /** 特长 */
    private String specialty;
    /** 可服务时间 */
    private String serviceTime;
    /** 申请原因 */
    private String reason;
    /** 状态: 0-待审核 1-通过 2-驳回 */
    private Integer status;
    /** 审核意见 */
    private String auditOpinion;
    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date auditTime;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 申请人用户名（关联查询） */
    private String username;
}
