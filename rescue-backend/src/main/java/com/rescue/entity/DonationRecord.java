package com.rescue.entity;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.Data;
import java.math.BigDecimal;
import java.util.Date;

/**
 * 捐赠记录实体类
 *
 * @author rescue
 */
@Data
public class DonationRecord {
    /** 记录ID */
    private Long id;
    /** 捐赠人ID */
    private Long userId;
    /** 捐赠人姓名 */
    private String donorName;
    /** 捐赠类型（0资金 1物资） */
    private Integer donationType;
    /** 金额 */
    private BigDecimal amount;
    /** 物资描述 */
    private String goodsDesc;
    /** 备注 */
    private String remark;
    /** 捐赠凭证图片 */
    private String certificateImage;
    /** 状态（0待确认 1已确认） */
    private Integer status;
    /** 捐赠时间 */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss", timezone = "Asia/Shanghai")
    private Date createTime;
}
