package com.rescue.controller;

import com.rescue.common.Result;
import com.rescue.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.annotation.Resource;
import java.util.Map;

/**
 * 仪表盘控制器
 * 提供首页统计数据和图表数据接口
 *
 * @author rescue
 */
@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    @Resource
    private DashboardService dashboardService;

    /**
     * 获取统计数据
     */
    @GetMapping("/stats")
    public Result<Map<String, Object>> getStats() {
        Map<String, Object> stats = dashboardService.getStats();
        return Result.success(stats);
    }

    /**
     * 获取图表数据
     */
    @GetMapping("/charts")
    public Result<Map<String, Object>> getCharts() {
        Map<String, Object> charts = dashboardService.getCharts();
        return Result.success(charts);
    }
}
