package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.util.Date;

/**
 * 救助记录实体类
 */
@Data
public class RescueRecord {
    /** 记录ID */
    private Long id;
    /** 动物ID */
    private Long animalId;
    /** 救助人 */
    private String rescuer;
    /** 救助时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date rescueTime;
    /** 救助地点 */
    private String rescueLocation;
    /** 动物情况描述 */
    private String animalCondition;
    /** 处理方式 */
    private String treatment;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;

    /** 动物名称（关联查询） */
    private String animalName;
}
