package com.animal.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 捐赠记录实体类
 */
@Data
public class DonationRecord {
    /** 记录ID */
    private Long id;
    /** 捐赠人ID */
    private Long userId;
    /** 捐赠人姓名 */
    private String donorName;
    /** 捐赠金额 */
    private BigDecimal amount;
    /** 捐赠说明 */
    private String description;
    /** 捐赠时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date donationTime;
    /** 创建时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date createTime;
    /** 更新时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "GMT+8")
    private Date updateTime;
}
