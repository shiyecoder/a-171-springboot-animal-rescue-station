package com.rescue.service.impl;

import com.rescue.mapper.AdoptionApplyMapper;
import com.rescue.mapper.AdoptionRecordMapper;
import com.rescue.mapper.AnimalInfoMapper;
import com.rescue.mapper.DonationRecordMapper;
import com.rescue.mapper.HelpPostMapper;
import com.rescue.mapper.RescueRecordMapper;
import com.rescue.mapper.VolunteerApplyMapper;
import com.rescue.service.DashboardService;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现类
 * 提供首页统计卡片数据和图表可视化数据的聚合查询
 *
 * @author rescue
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    @Resource
    private AnimalInfoMapper animalInfoMapper;

    @Resource
    private RescueRecordMapper rescueRecordMapper;

    @Resource
    private AdoptionApplyMapper adoptionApplyMapper;

    @Resource
    private DonationRecordMapper donationRecordMapper;

    @Resource
    private VolunteerApplyMapper volunteerApplyMapper;

    @Resource
    private HelpPostMapper helpPostMapper;

    @Resource
    private AdoptionRecordMapper adoptionRecordMapper;

    /**
     * 获取统计卡片数据
     * 包含：在站动物总数、本月救助数量、待审核领养申请数、本月捐赠总额
     */
    @Override
    public Map<String, Object> getStats() {
        Map<String, Object> stats = new HashMap<>();
        // 在站动物总数
        stats.put("animalTotal", animalInfoMapper.countTotal());
        // 本月救助数量
        stats.put("rescueThisMonth", rescueRecordMapper.countThisMonth());
        // 待审核领养申请数
        stats.put("pendingAdoption", adoptionApplyMapper.countPending());
        // 本月捐赠总额
        BigDecimal donationSum = donationRecordMapper.sumThisMonth();
        stats.put("donationThisMonth", donationSum != null ? donationSum : BigDecimal.ZERO);
        return stats;
    }

    /**
     * 获取图表数据
     * 包含七大图表的数据：
     * 1. rescueTrend - 救助趋势（近12个月按月统计）
     * 2. categoryPie - 动物分类饼图
     * 3. adoptionBar - 领养申请柱状图（近6个月按状态分组）
     * 4. donationArea - 捐赠金额面积图（近12个月）
     * 5. healthRing - 健康状态环形图
     * 6. volunteerLine - 志愿者申请折线图（近6个月）
     * 7. helpRate - 求助帖子处理率
     */
    @Override
    public Map<String, Object> getCharts() {
        Map<String, Object> charts = new HashMap<>();
        // 救助趋势（近12个月按月统计救助数量）
        List<Map<String, Object>> rescueTrend = animalInfoMapper.countRescueByMonth();
        charts.put("rescueTrend", rescueTrend);
        // 动物分类饼图（按分类统计动物数量）
        List<Map<String, Object>> categoryPie = animalInfoMapper.countByCategory();
        charts.put("categoryPie", categoryPie);
        // 领养申请柱状图（近6个月按状态分组统计）
        List<Map<String, Object>> adoptionBar = adoptionApplyMapper.countByMonth();
        charts.put("adoptionBar", adoptionBar);
        // 捐赠金额面积图（近12个月按月统计捐赠金额）
        List<Map<String, Object>> donationArea = donationRecordMapper.sumByMonth();
        charts.put("donationArea", donationArea);
        // 健康状态环形图（按健康状态统计动物数量）
        List<Map<String, Object>> healthRing = animalInfoMapper.countByHealthStatus();
        charts.put("healthRing", healthRing);
        // 志愿者申请折线图（近6个月按月统计）
        List<Map<String, Object>> volunteerLine = volunteerApplyMapper.countByMonth();
        charts.put("volunteerLine", volunteerLine);
        // 求助帖子处理率（已解决数/总数）
        Map<String, Object> helpRate = helpPostMapper.countProcessRate();
        charts.put("helpRate", helpRate);
        return charts;
    }
}
