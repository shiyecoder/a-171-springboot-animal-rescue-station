package com.rescue.mapper;

import com.rescue.entity.AdoptionApply;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 领养申请Mapper接口
 *
 * @author rescue
 */
public interface AdoptionApplyMapper {

    /** 分页查询申请列表 */
    List<AdoptionApply> findList(@Param("realName") String realName, @Param("auditStatus") Integer auditStatus,
                                 @Param("startTime") String startTime, @Param("endTime") String endTime,
                                 @Param("userId") Long userId,
                                 @Param("offset") int offset, @Param("limit") int limit);

    /** 查询申请总数 */
    long countList(@Param("realName") String realName, @Param("auditStatus") Integer auditStatus,
                   @Param("startTime") String startTime, @Param("endTime") String endTime,
                   @Param("userId") Long userId);

    /** 根据ID查询 */
    AdoptionApply findById(@Param("id") Long id);

    /** 新增申请 */
    int insert(AdoptionApply apply);

    /** 更新申请（审核） */
    int update(AdoptionApply apply);

    /** 待审核数量 */
    long countPending();

    /** 按月统计申请数量（近6个月，按状态分组） */
    List<Map<String, Object>> countByMonth();
}
