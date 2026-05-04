package modular.prosperity.service.impl.otherFunctions;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.otherFunctions.Reports;
import modular.prosperity.mapper.otherFunctions.ReportsMapper;
import modular.prosperity.service.otherFunctions.IReportsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ReportsServiceImpl extends ServiceImpl<ReportsMapper, Reports> implements IReportsService {

    @Override
    public R<String> createReport(Long userId, Long postId, Long taskId, String reason) {
        if (postId == null && taskId == null) {
            return R.fail("必须指定举报的帖子或任务");
        }
        if (reason == null || reason.trim().isEmpty()) {
            return R.fail("举报原因不能为空");
        }

        Reports report = new Reports();
        report.setUserId(userId);
        report.setPostId(postId);
        report.setTaskId(taskId);
        report.setReason(reason);
        report.setStatus("PENDING");
        report.setCreatedAt(LocalDateTime.now());
        this.save(report);

        return R.ok("举报提交成功");
    }

    @Override
    public Page<Reports> selectPageReports(PageBaseSearchParam param) {
        LambdaQueryWrapper<Reports> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Reports::getCreatedAt);
        return this.page(new Page<>(param.getCurrent(), param.getSize()), wrapper);
    }

    @Override
    public R<String> handleReport(Long reportId, String status, Long operatorId) {
        Reports report = this.getById(reportId);
        if (report == null) {
            return R.fail("举报不存在");
        }
        if (!"RESOLVED".equals(status) && !"REJECTED".equals(status)) {
            return R.fail("无效的处理状态，可选: RESOLVED, REJECTED");
        }
        report.setStatus(status);
        this.updateById(report);
        return R.ok("举报处理成功");
    }
}
