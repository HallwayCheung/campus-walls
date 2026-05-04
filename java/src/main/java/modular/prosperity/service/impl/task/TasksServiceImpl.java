package modular.prosperity.service.impl.task;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.wrapper.MyLambdaQueryWrapper;
import modular.prosperity.controller.task.param.TasksSearchParam;
import modular.prosperity.entity.task.TaskApplications;
import modular.prosperity.entity.task.Tasks;
import modular.prosperity.mapper.task.TasksMapper;
import modular.prosperity.service.otherFunctions.INotificationsService;
import modular.prosperity.service.otherFunctions.IPointsService;
import modular.prosperity.service.task.ITaskApplicationsService;
import modular.prosperity.service.task.ITasksService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Objects;

@Service
public class TasksServiceImpl extends ServiceImpl<TasksMapper, Tasks> implements ITasksService {

    @Autowired
    private TasksMapper tasksMapper;

    @Autowired
    private ITaskApplicationsService taskApplicationsService;

    @Autowired
    private INotificationsService notificationsService;

    @Autowired
    private IPointsService pointsService;


    @Override
    public Tasks getTask(Long id, Long userId) {
        // 查询任务
        Tasks tasks = tasksMapper.selectById(id);
        if (tasks == null) {
            throw new RuntimeException("帖子不存在");
        }

        return tasks;
    }

    @Override
    public Page<Tasks> selectPageTasks(TasksSearchParam param) {
        MyLambdaQueryWrapper<Tasks> lambdaQueryWrapper = new MyLambdaQueryWrapper<>();

        // 精确匹配发布者
        lambdaQueryWrapper.eq(ObjectUtils.isNotEmpty(param.getUserId()), Tasks::getUserId, param.getUserId());

        // 标题模糊匹配
        lambdaQueryWrapper.like(ObjectUtils.isNotEmpty(param.getTitle()), Tasks::getTitle, param.getTitle());

        // 要求/描述模糊匹配
        lambdaQueryWrapper.like(ObjectUtils.isNotEmpty(param.getRequirements()), Tasks::getRequirements, param.getRequirements());

        // tags 字段可能存储为 JSON 字符串，使用 like 做简单匹配
        lambdaQueryWrapper.like(ObjectUtils.isNotEmpty(param.getTags()), Tasks::getTags, param.getTags());

        // 奖励
        lambdaQueryWrapper.eq(ObjectUtils.isNotEmpty(param.getReward()), Tasks::getReward, param.getReward());

        // 创建时间精确匹配（若需范围请扩展）
        lambdaQueryWrapper.eq(ObjectUtils.isNotEmpty(param.getCreatedAt()), Tasks::getCreatedAt, param.getCreatedAt());

        // 综合模糊搜索：在标题、要求、标签中查找
        lambdaQueryWrapper.and(ObjectUtils.isNotEmpty(param.getSearchParam()), wrapper -> {
            wrapper.like(Tasks::getTitle, param.getSearchParam())
                    .or()
                    .like(Tasks::getRequirements, param.getSearchParam())
                    .or()
                    .like(Tasks::getTags, param.getSearchParam());
        });

        // 排序：按创建时间升降序（param.getIsAsc() == 1 为升序，否则降序）
        lambdaQueryWrapper.orderBy(true, Objects.equals(param.getIsAsc(), 1), Tasks::getCreatedAt);

        // 执行分页查询并返回
        Page<Tasks> page = tasksMapper.selectPage(new Page<>(param.getCurrent(), param.getSize()), lambdaQueryWrapper);
        return page;
    }

    @Override
    public R<String> manageApplication(Long applicationId, Integer action, Long userId) {
        TaskApplications application = taskApplicationsService.getById(applicationId);
        if (application == null) {
            return R.fail("申请不存在");
        }
        Tasks task = this.getById(application.getTaskId());
        if (task == null || !task.getUserId().equals(userId)) {
            return R.fail("无权限操作");
        }
        if (action == 1) {
            application.setStatus(action);
            task.setStatus(1);
            // 通知申请者已被接受
            notificationsService.createNotification(
                    application.getUserId(), "TASK_ACCEPTED", null, null, task.getId());
        } else if (action == 2) {
            application.setStatus(action);
        } else {
            return R.fail("无效操作");
        }
        application.setUpdatedAt(LocalDateTime.now());
        boolean success = taskApplicationsService.updateById(application);
        return success ? R.ok("操作成功") : R.fail("操作失败");
    }

    @Override
    public R<String> markTaskComplete(Long taskId, Long userId) {
        Tasks task = this.getById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            return R.fail("无权限操作");
        }
        task.setStatus(2);
        task.setUpdatedAt(LocalDateTime.now());
        boolean success = this.updateById(task);

        if (success) {
            // 任务完成，给发布者加积分
            pointsService.addPoints(userId, 20, "TASK_COMPLETE");
        }

        return success ? R.ok("任务已标记为完成") : R.fail("操作失败");
    }

    @Override
    public R<String> cancelTask(Long taskId, Long userId) {
        Tasks task = this.getById(taskId);
        if (task == null || !task.getUserId().equals(userId)) {
            return R.fail("无权限操作或任务不存在");
        }
        task.setStatus(3);
        task.setUpdatedAt(LocalDateTime.now());
        boolean success = this.updateById(task);
        return success ? R.ok("任务已取消") : R.fail("取消任务失败");
    }

}
