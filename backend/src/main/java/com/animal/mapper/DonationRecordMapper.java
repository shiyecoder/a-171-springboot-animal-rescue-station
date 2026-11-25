package com.animal.mapper;

import com.animal.entity.DonationRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/**
 * 捐赠记录Mapper接口
 */
@Mapper
public interface DonationRecordMapper {

    /**
     * 分页查询捐赠记录列表
     */
    List<DonationRecord> selectPage(@Param("donorName") String donorName, @Param("userId") Long userId);

    /**
     * 根据ID查询捐赠记录
     */
    DonationRecord selectById(@Param("id") Long id);

    /**
     * 新增捐赠记录
     */
    int insert(DonationRecord record);

    /**
     * 更新捐赠记录
     */
    int update(DonationRecord record);

    /**
     * 根据ID删除捐赠记录
     */
    int deleteById(@Param("id") Long id);

    /**
     * 统计捐赠总金额
     */
    BigDecimal sumTotal();

    /**
     * 按月份统计捐赠记录数量
     */
    List<Map<String, Object>> countByMonth();
}
