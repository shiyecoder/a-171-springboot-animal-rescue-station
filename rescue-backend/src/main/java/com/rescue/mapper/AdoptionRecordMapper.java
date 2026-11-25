package com.rescue.mapper;

import com.rescue.entity.AdoptionRecord;
import org.apache.ibatis.annotations.Param;
import java.util.List;

/**
 * 领养记录Mapper接口
 *
 * @author rescue
 */
public interface AdoptionRecordMapper {

    /** 分页查询领养记录 */
    List<AdoptionRecord> findList(@Param("username") String username, @Param("nickname") String nickname,
                                  @Param("animalName") String animalName, @Param("followStatus") Integer followStatus,
                                  @Param("offset") int offset, @Param("limit") int limit);

    /** 查询领养记录总数 */
    long countList(@Param("username") String username, @Param("nickname") String nickname,
                   @Param("animalName") String animalName, @Param("followStatus") Integer followStatus);

    /** 根据ID查询 */
    AdoptionRecord findById(@Param("id") Long id);

    /** 新增领养记录 */
    int insert(AdoptionRecord record);

    /** 更新领养记录（回访） */
    int update(AdoptionRecord record);

    /** 成功领养总数 */
    long countTotal();
}
