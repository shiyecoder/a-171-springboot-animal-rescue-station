package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 领养记录实体类
 *
 * @author rescue
 */
@Data
public class AdoptionRecord {
    /** 记录ID */
    private Long id;
    /** 关联申请ID */
    private Long applyId;
    /** 领养人ID */
    private Long userId;
    /** 动物ID */
    private Long animalId;
    /** 领养时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date adoptTime;
    /** 回访状态（0待回访 1已回访） */
    private Integer followStatus;
    /** 回访记录 */
    private String followRemark;
    /** 回访时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date followTime;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;

    // ===== 非数据库字段 =====
    /** 动物名称 */
    private String animalName;
    /** 领养人用户名 */
    private String username;
    /** 领养人昵称 */
    private String nickname;
}
