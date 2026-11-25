package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 动物信息实体类
 */
@Data
public class AnimalInfo {
    /** 动物ID */
    private Long id;
    /** 动物名称 */
    private String name;
    /** 分类ID */
    private Long categoryId;
    /** 性别: 0-未知 1-公 2-母 */
    private Integer gender;
    /** 年龄 */
    private String age;
    /** 体重(kg) */
    private BigDecimal weight;
    /** 健康状况 */
    private String healthStatus;
    /** 性格描述 */
    private String characterDesc;
    /** 救助故事 */
    private String rescueStory;
    /** 照片路径（封面） */
    private String image;
    /** 视频路径 */
    private String video;
    /** 救助时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date rescueTime;
    /** 状态: 1-待救助 2-救助中 3-待领养 4-已领养 */
    private Integer status;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 分类名称（关联查询） */
    private String categoryName;
}
