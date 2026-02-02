package com.property.doc.user.controller;

import com.property.doc.common.model.Result;
import com.property.doc.user.service.DashboardService;
import com.property.doc.user.vo.DashboardVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

/**
 * 数据看板控制器
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/dashboard")
@RequiredArgsConstructor
@Tag(name = "数据看板", description = "工作中心数据看板API")
public class DashboardController {

    private final DashboardService dashboardService;

    /**
     * 获取完整数据看板
     */
    @GetMapping
    @Operation(summary = "获取数据看板", description = "获取用户个性化数据看板（包含所有模块）")
    public Result<DashboardVO> getDashboard() {
        log.info("获取数据看板");
        DashboardVO dashboard = dashboardService.getDashboard();
        return Result.success(dashboard);
    }

    /**
     * 获取统计指标卡片
     */
    @GetMapping("/statistics")
    @Operation(summary = "获取统计指标", description = "获取顶部统计指标卡片数据")
    public Result<DashboardVO.StatisticsCards> getStatistics() {
        log.info("获取统计指标");
        DashboardVO.StatisticsCards statistics = dashboardService.getStatisticsCards();
        return Result.success(statistics);
    }

    /**
     * 获取流程审批趋势
     */
    @GetMapping("/approval-trend")
    @Operation(summary = "获取审批趋势", description = "获取过去30天流程审批趋势数据")
    public Result<DashboardVO.ApprovalTrend> getApprovalTrend() {
        log.info("获取审批趋势");
        DashboardVO.ApprovalTrend trend = dashboardService.getApprovalTrend();
        return Result.success(trend);
    }

    /**
     * 获取文档统计
     */
    @GetMapping("/document-statistics")
    @Operation(summary = "获取文档统计", description = "获取文档生成统计数据")
    public Result<DashboardVO.DocumentStatistics> getDocumentStatistics() {
        log.info("获取文档统计");
        DashboardVO.DocumentStatistics statistics = dashboardService.getDocumentStatistics();
        return Result.success(statistics);
    }

    /**
     * 获取风险雷达
     */
    @GetMapping("/risk-radar")
    @Operation(summary = "获取风险雷达", description = "获取风险雷达数据")
    public Result<DashboardVO.RiskRadar> getRiskRadar() {
        log.info("获取风险雷达");
        DashboardVO.RiskRadar radar = dashboardService.getRiskRadar();
        return Result.success(radar);
    }

    /**
     * 获取项目进度
     */
    @GetMapping("/project-progress")
    @Operation(summary = "获取项目进度", description = "获取当前负责项目进度列表")
    public Result<java.util.List<DashboardVO.ProjectProgress>> getProjectProgress() {
        log.info("获取项目进度");
        java.util.List<DashboardVO.ProjectProgress> progress = dashboardService.getProjectProgress();
        return Result.success(progress);
    }

    /**
     * 获取近期动态
     */
    @GetMapping("/recent-activities")
    @Operation(summary = "获取近期动态", description = "获取最新草稿、待审批和通知")
    public Result<DashboardVO.RecentActivities> getRecentActivities() {
        log.info("获取近期动态");
        DashboardVO.RecentActivities activities = dashboardService.getRecentActivities();
        return Result.success(activities);
    }

    /**
     * 刷新数据看板
     */
    @PostMapping("/refresh")
    @Operation(summary = "刷新数据看板", description = "清除缓存并刷新数据")
    public Result<Void> refreshDashboard() {
        log.info("刷新数据看板");
        dashboardService.refreshDashboard();
        return Result.success("刷新成功");
    }
}
