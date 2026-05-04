package modular.prosperity.service.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.otherFunctions.Reports;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IReportsService extends IService<Reports> {

    R<String> createReport(Long userId, Long postId, Long taskId, String reason);

    Page<Reports> selectPageReports(PageBaseSearchParam param);

    R<String> handleReport(Long reportId, String status, Long operatorId);
}
