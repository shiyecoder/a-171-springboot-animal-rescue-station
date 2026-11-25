package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 动物信息实体类
 *
 * @author rescue
 */
@Data
public class AnimalInfo {
    /** 动物ID */
    private Long id;
    /** 动物名称 */
    private String animalName;
    /** 分类ID */
    private Long categoryId;
    /** 品种 */
    private String breed;
    /** 性别（0未知 1公 2母） */
    private Integer gender;
    /** 年龄描述 */
    private String age;
    /** 体重(kg) */
    private BigDecimal weight;
    /** 毛色 */
    private String color;
    /** 照片路径 */
    private String image;
    /** 健康状态（0待检查 1健康 2治疗中 3已康复） */
    private Integer healthStatus;
    /** 是否绝育（0否 1是） */
    private Integer isSterilized;
    /** 详细描述 */
    private String description;
    /** 救助地点 */
    private String rescueLocation;
    /** 救助时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date rescueTime;
    /** 领养状态（0待领养 1申请中 2已领养） */
    private Integer adoptStatus;
    /** 状态（0下架 1上架） */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date updateTime;

    // ===== 非数据库字段 =====
    /** 分类名称 */
    private String categoryName;
}
