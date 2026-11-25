package com.rescue.mapper;

import com.rescue.entity.DonationRecord;
import org.apache.ibatis.annotations.Param;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 捐赠记录Mapper接口
 *
 * @author rescue
 */
public interface DonationRecordMapper {

    /** 分页查询捐赠记录 */
    List<DonationRecord> findList(@Param("donorName") String donorName, @Param("donationType") Integer donationType,
                                  @Param("status") Integer status, @Param("userId") Long userId,
                                  @Param("offset") int offset, @Param("limit") int limit);

    /** 查询捐赠记录总数 */
    long countList(@Param("donorName") String donorName, @Param("donationType") Integer donationType,
                   @Param("status") Integer status, @Param("userId") Long userId);

    /** 根据ID查询 */
    DonationRecord findById(@Param("id") Long id);

    /** 新增捐赠记录 */
    int insert(DonationRecord record);

    /** 更新状态 */
    int update(DonationRecord record);

    /** 删除 */
    int deleteById(@Param("id") Long id);

    /** 本月捐赠总额 */
    BigDecimal sumThisMonth();

    /** 按月统计捐赠金额（近12个月） */
    List<Map<String, Object>> sumByMonth();
}
