package com.property.doc.user.service.impl;

import com.property.doc.common.model.TenantContext;
import com.property.doc.user.service.DashboardService;
import com.property.doc.user.vo.DashboardVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Random;

/**
 * 数据看板服务实现
 * 注: 当前为模拟数据实现，实际应从数据库查询
 */
@Slf4j
@Service
public class DashboardServiceImpl implements DashboardService {

    private static final Random RANDOM = new Random();
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    @Override
    @Cacheable(value = "dashboard", key = "#root.target.getCacheKey()")
    public DashboardVO getDashboard() {
        log.info("获取用户数据看板, userId: {}, tenantId: {}",
                 TenantContext.getUserId(), TenantContext.getTenantId());

        DashboardVO dashboard = new DashboardVO();
        dashboard.setStatisticsCards(getStatisticsCards());
        dashboard.setApprovalTrend(getApprovalTrend());
        dashboard.setDocumentStatistics(getDocumentStatistics());
        dashboard.setRiskRadar(getRiskRadar());
        dashboard.setProjectProgress(getProjectProgress());
        dashboard.setRecentActivities(getRecentActivities());

        return dashboard;
    }

    @Override
    public DashboardVO.StatisticsCards getStatisticsCards() {
        DashboardVO.StatisticsCards cards = new DashboardVO.StatisticsCards();

        // 模拟数据 - 实际应从数据库查询
        cards.setTodoCount(8);
        cards.setWeekDocumentCount(23);
        cards.setApprovalInProgressCount(5);
        cards.setRiskWarningCount(3);

        // 项目汇总
        DashboardVO.StatisticsCards.ProjectSummary projectSummary =
            new DashboardVO.StatisticsCards.ProjectSummary();
        projectSummary.setStartedCount(6);
        projectSummary.setCompletedCount(12);
        projectSummary.setDelayedCount(2);
        projectSummary.setTotalCount(20);
        cards.setProjectSummary(projectSummary);

        return cards;
    }

    @Override
    public DashboardVO.ApprovalTrend getApprovalTrend() {
        DashboardVO.ApprovalTrend trend = new DashboardVO.ApprovalTrend();

        List<String> dates = new ArrayList<>();
        List<Integer> applyCount = new ArrayList<>();
        List<Double> passRate = new ArrayList<>();
        List<Double> avgDuration = new ArrayList<>();

        // 生成过去30天的数据
        LocalDate today = LocalDate.now();
        for (int i = 29; i >= 0; i--) {
            LocalDate date = today.minusDays(i);
            dates.add(date.format(DateTimeFormatter.ofPattern("MM-dd")));

            // 模拟数据
            applyCount.add(5 + RANDOM.nextInt(15));
            passRate.add(75.0 + RANDOM.nextDouble() * 20);
            avgDuration.add(2.0 + RANDOM.nextDouble() * 6);
        }

        trend.setDates(dates);
        trend.setApplyCount(applyCount);
        trend.setPassRate(passRate);
        trend.setAvgDuration(avgDuration);

        return trend;
    }

    @Override
    public DashboardVO.DocumentStatistics getDocumentStatistics() {
        DashboardVO.DocumentStatistics statistics = new DashboardVO.DocumentStatistics();

        // 文档类型
        List<String> types = Arrays.asList("合同协议", "招标文件", "通知公告", "函件", "报告");
        statistics.setDocumentTypes(types);

        // 本月和上月数据
        List<Integer> currentMonth = Arrays.asList(45, 32, 28, 18, 15);
        List<Integer> lastMonth = Arrays.asList(38, 29, 25, 20, 12);
        statistics.setCurrentMonthCount(currentMonth);
        statistics.setLastMonthCount(lastMonth);

        // 计算增长率
        List<Double> growthRate = new ArrayList<>();
        for (int i = 0; i < types.size(); i++) {
            double rate = ((currentMonth.get(i) - lastMonth.get(i)) * 100.0) / lastMonth.get(i);
            growthRate.add(Math.round(rate * 10) / 10.0);
        }
        statistics.setGrowthRate(growthRate);

        // TOP5热门模板
        List<DashboardVO.DocumentStatistics.TopTemplate> topTemplates = new ArrayList<>();
        String[] templateNames = {
            "物业服务合同标准模板",
            "设备维修保养合同",
            "招标文件通用模板",
            "费用催缴函模板",
            "入职通知书模板"
        };
        Integer[] usageCounts = {234, 156, 128, 89, 67};
        int total = Arrays.stream(usageCounts).mapToInt(Integer::intValue).sum();

        for (int i = 0; i < templateNames.length; i++) {
            DashboardVO.DocumentStatistics.TopTemplate template =
                new DashboardVO.DocumentStatistics.TopTemplate();
            template.setTemplateName(templateNames[i]);
            template.setUsageCount(usageCounts[i]);
            template.setPercentage(Math.round(usageCounts[i] * 1000.0 / total) / 10.0);
            topTemplates.add(template);
        }
        statistics.setTopTemplates(topTemplates);

        return statistics;
    }

    @Override
    public DashboardVO.RiskRadar getRiskRadar() {
        DashboardVO.RiskRadar radar = new DashboardVO.RiskRadar();

        // 风险维度
        List<String> dimensions = Arrays.asList(
            "合同条款", "资质审查", "金额核对", "时间约定", "违约责任", "争议解决"
        );
        radar.setDimensions(dimensions);

        // 风险值（0-100，值越高风险越大）
        List<Integer> riskValues = Arrays.asList(35, 48, 22, 65, 40, 30);
        radar.setRiskValues(riskValues);

        // 高风险项目
        List<DashboardVO.RiskRadar.RiskItem> highRiskItems = new ArrayList<>();

        DashboardVO.RiskRadar.RiskItem item1 = new DashboardVO.RiskRadar.RiskItem();
        item1.setCategory("时间约定");
        item1.setTitle("万达广场项目合同 - 交付期限条款缺失");
        item1.setLevel("HIGH");
        item1.setDescription("合同中未明确约定具体交付时间和延期责任");
        item1.setLink("/document/detail?id=1001");
        highRiskItems.add(item1);

        DashboardVO.RiskRadar.RiskItem item2 = new DashboardVO.RiskRadar.RiskItem();
        item2.setCategory("资质审查");
        item2.setTitle("供应商资质证书即将到期");
        item2.setDescription("ABC保洁公司营业执照将于30天后到期");
        item2.setLevel("MEDIUM");
        item2.setLink("/system/supplier?id=2002");
        highRiskItems.add(item2);

        DashboardVO.RiskRadar.RiskItem item3 = new DashboardVO.RiskRadar.RiskItem();
        item3.setCategory("合同条款");
        item3.setTitle("保密条款不符合集团标准");
        item3.setDescription("检测到3份合同未使用集团标准保密条款");
        item3.setLevel("HIGH");
        item3.setLink("/compliance/check?type=confidentiality");
        highRiskItems.add(item3);

        radar.setHighRiskItems(highRiskItems);

        return radar;
    }

    @Override
    public List<DashboardVO.ProjectProgress> getProjectProgress() {
        List<DashboardVO.ProjectProgress> progressList = new ArrayList<>();

        // 模拟项目数据
        String[][] projects = {
            {"万达广场物业服务项目", "WDGC2024001", "85.5", "ONGOING", "2024-01-01", "2024-12-31", "false", "0", "张经理"},
            {"CBD写字楼保洁项目", "CBD2024002", "62.3", "ONGOING", "2024-02-01", "2024-06-30", "false", "0", "李经理"},
            {"绿化养护年度项目", "LHYH2024003", "45.8", "ONGOING", "2024-03-01", "2024-12-31", "false", "0", "王经理"},
            {"设备维护改造项目", "SBWH2024004", "30.2", "PAUSED", "2024-01-15", "2024-05-15", "true", "15", "赵经理"},
            {"新建小区物业入驻项目", "XJXQ2024005", "95.7", "ONGOING", "2023-12-01", "2024-03-31", "false", "0", "孙经理"}
        };

        for (String[] proj : projects) {
            DashboardVO.ProjectProgress progress = new DashboardVO.ProjectProgress();
            progress.setProjectId(Long.parseLong(proj[1].substring(proj[1].length() - 3)));
            progress.setProjectName(proj[0]);
            progress.setProjectCode(proj[1]);
            progress.setProgress(Double.parseDouble(proj[2]));
            progress.setStatus(proj[3]);
            progress.setStartDate(proj[4]);
            progress.setEndDate(proj[5]);
            progress.setIsDelayed(Boolean.parseBoolean(proj[6]));
            progress.setDelayedDays(Integer.parseInt(proj[7]));
            progress.setManagerName(proj[8]);
            progressList.add(progress);
        }

        return progressList;
    }

    @Override
    public DashboardVO.RecentActivities getRecentActivities() {
        DashboardVO.RecentActivities activities = new DashboardVO.RecentActivities();

        // 最新文档草稿
        List<DashboardVO.RecentActivities.DocumentItem> drafts = new ArrayList<>();
        String[][] draftData = {
            {"物业服务合同-恒大项目", "合同协议", "2024-01-20 14:30", "张三", "DRAFT"},
            {"保洁服务招标文件", "招标文件", "2024-01-19 10:15", "李四", "DRAFT"},
            {"维修费用催缴函", "函件", "2024-01-18 16:45", "王五", "DRAFT"}
        };
        for (int i = 0; i < draftData.length; i++) {
            DashboardVO.RecentActivities.DocumentItem item =
                new DashboardVO.RecentActivities.DocumentItem();
            item.setId((long) (i + 1));
            item.setDocName(draftData[i][0]);
            item.setDocType(draftData[i][1]);
            item.setCreateTime(draftData[i][2]);
            item.setCreateBy(draftData[i][3]);
            item.setStatus(draftData[i][4]);
            drafts.add(item);
        }
        activities.setRecentDrafts(drafts);

        // 待审批流程
        List<DashboardVO.RecentActivities.ApprovalItem> approvals = new ArrayList<>();
        String[][] approvalData = {
            {"《万达广场物业服务合同》审批", "合同审批", "2024-01-20 09:00", "张经理", "法务审核", "1", "HIGH"},
            {"《保洁服务招标文件》审核", "招标审批", "2024-01-19 14:20", "李专员", "采购部审批", "2", "NORMAL"},
            {"《设备维护方案》签字", "方案审批", "2024-01-18 11:30", "王主管", "部门负责人审批", "3", "NORMAL"}
        };
        for (int i = 0; i < approvalData.length; i++) {
            DashboardVO.RecentActivities.ApprovalItem item =
                new DashboardVO.RecentActivities.ApprovalItem();
            item.setId((long) (i + 100));
            item.setTitle(approvalData[i][0]);
            item.setProcessType(approvalData[i][1]);
            item.setStartTime(approvalData[i][2]);
            item.setStartUser(approvalData[i][3]);
            item.setCurrentNode(approvalData[i][4]);
            item.setWaitingDays(Integer.parseInt(approvalData[i][5]));
            item.setPriority(approvalData[i][6]);
            approvals.add(item);
        }
        activities.setPendingApprovals(approvals);

        // 重要通知
        List<DashboardVO.RecentActivities.NoticeItem> notices = new ArrayList<>();
        String[][] noticeData = {
            {"系统维护通知", "系统将于本周六凌晨2:00-4:00进行维护升级", "SYSTEM", "2024-01-20 10:00", "false"},
            {"新功能上线", "AI智能审核功能已上线，欢迎体验", "FEATURE", "2024-01-19 15:30", "false"},
            {"模板库更新", "模板库已更新，新增10个行业标准模板", "UPDATE", "2024-01-18 09:00", "true"}
        };
        for (int i = 0; i < noticeData.length; i++) {
            DashboardVO.RecentActivities.NoticeItem item =
                new DashboardVO.RecentActivities.NoticeItem();
            item.setId((long) (i + 200));
            item.setTitle(noticeData[i][0]);
            item.setContent(noticeData[i][1]);
            item.setType(noticeData[i][2]);
            item.setPublishTime(noticeData[i][3]);
            item.setIsRead(Boolean.parseBoolean(noticeData[i][4]));
            notices.add(item);
        }
        activities.setImportantNotices(notices);

        return activities;
    }

    @Override
    @CacheEvict(value = "dashboard", key = "#root.target.getCacheKey()")
    public void refreshDashboard() {
        log.info("刷新数据看板缓存, userId: {}, tenantId: {}",
                 TenantContext.getUserId(), TenantContext.getTenantId());
    }

    /**
     * 获取缓存Key
     */
    public String getCacheKey() {
        return TenantContext.getTenantId() + ":" + TenantContext.getUserId();
    }
}
