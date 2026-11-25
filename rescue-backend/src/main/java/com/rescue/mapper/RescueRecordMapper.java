package com.rescue.mapper;

import com.rescue.entity.RescueRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 救助记录Mapper接口
 *
 * @author rescue
 */
public interface RescueRecordMapper {

    /** 分页查询救助记录 */
    List<RescueRecord> findList(@Param("rescuer") String rescuer, @Param("rescueLocation") String rescueLocation,
                                @Param("status") Integer status, @Param("startTime") String startTime,
                                @Param("endTime") String endTime, @Param("offset") int offset, @Param("limit") int limit);

    /** 查询救助记录总数 */
    long countList(@Param("rescuer") String rescuer, @Param("rescueLocation") String rescueLocation,
                   @Param("status") Integer status, @Param("startTime") String startTime, @Param("endTime") String endTime);

    /** 根据ID查询 */
    RescueRecord findById(@Param("id") Long id);

    /** 新增 */
    int insert(RescueRecord record);

    /** 更新 */
    int update(RescueRecord record);

    /** 删除 */
    int deleteById(@Param("id") Long id);

    /** 本月救助数量 */
    long countThisMonth();
}
