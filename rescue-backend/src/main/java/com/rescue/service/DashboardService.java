package com.rescue.service;

import java.util.Map;

/**
 * 仪表盘服务接口
 * 提供首页统计数据和图表数据的获取功能
 *
 * @author rescue
 */
public interface DashboardService {

    /**
     * 获取统计数据
     * 包含：动物总数、本月救助数、待领养数、本月捐赠额
     *
     * @return 统计数据Map
     */
    Map<String, Object> getStats();

    /**
     * 获取图表数据
     * 包含：救助趋势、分类饼图、领养柱状图、捐赠面积图、健康环形图、志愿者折线图、求助处理率
     *
     * @return 图表数据Map
     */
    Map<String, Object> getCharts();
}
