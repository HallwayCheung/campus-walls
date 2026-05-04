package modular.prosperity.controller.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import io.swagger.annotations.ApiParam;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.entity.otherFunctions.Reports;
import modular.prosperity.service.otherFunctions.IReportsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/reports")
@Api(tags = {"举报"})
public class ReportsController {

    @Autowired
    private IReportsService reportsService;

    @PostMapping("/submit")
    @ApiOperation("提交举报")
    @RequiresRole(0)
    public R<String> submit(@RequestBody Map<String, Object> params) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();

        Long postId = params.get("postId") != null ? Long.valueOf(params.get("postId").toString()) : null;
        Long taskId = params.get("taskId") != null ? Long.valueOf(params.get("taskId").toString()) : null;
        String reason = (String) params.get("reason");

        return reportsService.createReport(userId, postId, taskId, reason);
    }

    @PostMapping("/list")
    @ApiOperation("管理员分页查看举报列表")
    @RequiresRole(1)
    public R<PageBaseReturnParam<Reports>> list(@RequestBody(required=false) PageBaseSearchParam param) {
        if (param == null) {
            param = new PageBaseSearchParam();
        }
        Page<Reports> page = reportsService.selectPageReports(param);
        return R.page(PageBaseReturnParam.ok(page));
    }

    @PostMapping("/handle")
    @ApiOperation("管理员处理举报")
    @RequiresRole(1)
    public R<String> handle(
            @RequestParam Long reportId,
            @ApiParam("处理状态: RESOLVED 或 REJECTED") @RequestParam String status) {
        Long operatorId = PermissionInterceptor.USER_ID_HOLDER.get();
        return reportsService.handleReport(reportId, status, operatorId);
    }
}
