package com.rescue.mapper;

import com.rescue.entity.VolunteerApply;
import org.apache.ibatis.annotations.Param;
import java.util.List;
import java.util.Map;

/**
 * 志愿者申请Mapper接口
 *
 * @author rescue
 */
public interface VolunteerApplyMapper {

    /** 分页查询申请列表 */
    List<VolunteerApply> findList(@Param("realName") String realName, @Param("auditStatus") Integer auditStatus,
                                  @Param("userId") Long userId,
                                  @Param("offset") int offset, @Param("limit") int limit);

    /** 查询申请总数 */
    long countList(@Param("realName") String realName, @Param("auditStatus") Integer auditStatus,
                   @Param("userId") Long userId);

    /** 根据ID查询 */
    VolunteerApply findById(@Param("id") Long id);

    /** 新增申请 */
    int insert(VolunteerApply apply);

    /** 更新（审核） */
    int update(VolunteerApply apply);

    /** 删除 */
    int deleteById(@Param("id") Long id);

    /** 已通过志愿者总数 */
    long countApproved();

    /** 按月统计申请数量（近6个月） */
    List<Map<String, Object>> countByMonth();
}
