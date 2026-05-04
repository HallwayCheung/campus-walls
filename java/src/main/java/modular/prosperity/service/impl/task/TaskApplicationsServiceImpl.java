package modular.prosperity.service.impl.task;

import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.task.TaskApplications;
import modular.prosperity.entity.task.Tasks;
import modular.prosperity.mapper.task.TaskApplicationsMapper;
import modular.prosperity.service.otherFunctions.INotificationsService;
import modular.prosperity.service.task.ITaskApplicationsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import modular.prosperity.service.task.ITasksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskApplicationsServiceImpl extends ServiceImpl<TaskApplicationsMapper, TaskApplications> implements ITaskApplicationsService {

    @Autowired
    private ITasksService tasksService;

    @Autowired
    private INotificationsService notificationsService;

    @Override
    public R<String> applyForTask(TaskApplications application) {
        Long userId = modular.prosperity.constant.utils.PermissionInterceptor.USER_ID_HOLDER.get();
        Tasks task = tasksService.getById(application.getTaskId());
        if (task != null && task.getUserId().equals(userId)) {
            return R.fail("发布者不能申请自己的任务");
        }
        application.setUserId(userId);
        application.setStatus(0);
        application.setCreatedAt(LocalDateTime.now());
        application.setUpdatedAt(LocalDateTime.now());
        boolean success = this.save(application);

        if (success && task != null) {
            // 给任务发布者发送通知
            notificationsService.createNotification(
                    task.getUserId(), "TASK_APPLY", null, null, task.getId());
        }

        return success ? R.ok("申请成功") : R.fail("申请失败");
    }

    @Override
    public R<List<TaskApplications>> getApplicationsByTask(Long taskId, Long userId) {
        Tasks task = tasksService.getById(taskId);
        if (task == null) {
            return R.fail("任务不存在");
        }
        if (!task.getUserId().equals(userId)) {
            return R.fail("无权限查看此任务的申请列表");
        }
        List<TaskApplications> applications = this.lambdaQuery()
                .eq(TaskApplications::getTaskId, taskId)
                .list();
        return R.ok(applications);
    }

    @Override
    public R<String> deleteApplication(Long applicationId, Long userId) {
        TaskApplications application = this.getById(applicationId);
        if (application == null || !application.getUserId().equals(userId)) {
            return R.fail("无权限操作或申请不存在");
        }
        boolean success = this.removeById(applicationId);
        return success ? R.ok("申请已取消") : R.fail("取消申请失败");
    }
}
