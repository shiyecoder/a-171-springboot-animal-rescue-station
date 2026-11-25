package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 领养申请实体类
 *
 * @author rescue
 */
@Data
public class AdoptionApply {
    /** 申请ID */
    private Long id;
    /** 申请人ID */
    private Long userId;
    /** 动物ID */
    private Long animalId;
    /** 真实姓名 */
    private String realName;
    /** 联系电话 */
    private String phone;
    /** 家庭地址 */
    private String address;
    /** 领养理由 */
    private String reason;
    /** 养宠经验 */
    private String experience;
    /** 审核状态（0待审核 1通过 2拒绝） */
    private Integer auditStatus;
    /** 审核备注 */
    private String auditRemark;
    /** 审核时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date auditTime;
    /** 审核人ID */
    private Long auditBy;
    /** 申请时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 动物名称 */
    private String animalName;
    /** 申请人用户名 */
    private String username;
}
