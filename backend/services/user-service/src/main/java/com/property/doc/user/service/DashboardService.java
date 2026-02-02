package com.property.doc.user.service;

import com.property.doc.user.vo.DashboardVO;

/**
 * 数据看板服务接口
 */
public interface DashboardService {

    /**
     * 获取用户个性化数据看板
     * 根据用户角色和权限返回定制化数据
     *
     * @return 数据看板VO
     */
    DashboardVO getDashboard();

    /**
     * 获取统计指标卡片数据
     *
     * @return 统计指标
     */
    DashboardVO.StatisticsCards getStatisticsCards();

    /**
     * 获取流程审批趋势（过去30天）
     *
     * @return 审批趋势
     */
    DashboardVO.ApprovalTrend getApprovalTrend();

    /**
     * 获取文档生成统计
     *
     * @return 文档统计
     */
    DashboardVO.DocumentStatistics getDocumentStatistics();

    /**
     * 获取风险雷达数据
     *
     * @return 风险雷达
     */
    DashboardVO.RiskRadar getRiskRadar();

    /**
     * 获取项目进度列表
     *
     * @return 项目进度列表
     */
    java.util.List<DashboardVO.ProjectProgress> getProjectProgress();

    /**
     * 获取近期动态
     *
     * @return 近期动态
     */
    DashboardVO.RecentActivities getRecentActivities();

    /**
     * 刷新数据看板（清除缓存）
     */
    void refreshDashboard();
}
