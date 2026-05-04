package modular.prosperity.controller.task;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.entity.task.TaskApplications;
import modular.prosperity.service.task.ITaskApplicationsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/task-applications")
@Api(tags = {"任务申请"})
public class TaskApplicationsController {

    @Autowired
    private ITaskApplicationsService taskApplicationsService;

    @PostMapping("/apply")
    @ApiOperation("用户申请任务")
    @RequiresRole(0)
    public R<String> applyForTask(@RequestBody TaskApplications application) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return taskApplicationsService.applyForTask(application);
    }

    @GetMapping("/viewApplications")
    @ApiOperation("发布者查看任务申请")
    @RequiresRole(0)
    public R<List<TaskApplications>> viewApplications(@RequestParam Long taskId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return taskApplicationsService.getApplicationsByTask(taskId, userId);
    }

    @DeleteMapping("/deleteApplication")
    @ApiOperation("申请者取消自己的任务申请")
    @RequiresRole(0)
    public R<String> deleteApplication(@RequestParam Long applicationId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return taskApplicationsService.deleteApplication(applicationId, userId);
    }


}
