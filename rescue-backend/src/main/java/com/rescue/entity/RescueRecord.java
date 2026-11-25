package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 救助记录实体类
 *
 * @author rescue
 */
@Data
public class RescueRecord {
    /** 记录ID */
    private Long id;
    /** 关联动物ID */
    private Long animalId;
    /** 救助人 */
    private String rescuer;
    /** 救助地点 */
    private String rescueLocation;
    /** 救助时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date rescueTime;
    /** 救助情况描述 */
    private String description;
    /** 现场照片路径 */
    private String image;
    /** 救助费用 */
    private BigDecimal cost;
    /** 处理状态（0待处理 1处理中 2已完成） */
    private Integer status;
    /** 创建人ID */
    private Long createBy;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 动物名称 */
    private String animalName;
}
