package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 志愿者申请实体类
 *
 * @author rescue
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
    /** 特长/技能 */
    private String skill;
    /** 可服务时间 */
    private String availableTime;
    /** 申请动机 */
    private String motivation;
    /** 审核状态（0待审核 1通过 2拒绝） */
    private Integer auditStatus;
    /** 审核备注 */
    private String auditRemark;
    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 申请人用户名 */
    private String username;
}
