package modular.prosperity.service.impl.task;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.task.TaskApplications;
import modular.prosperity.entity.task.TaskRatings;
import modular.prosperity.entity.task.Tasks;
import modular.prosperity.mapper.task.TaskRatingsMapper;
import modular.prosperity.service.task.ITaskApplicationsService;
import modular.prosperity.service.task.ITaskRatingsService;
import modular.prosperity.service.task.ITasksService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class TaskRatingsServiceImpl extends ServiceImpl<TaskRatingsMapper, TaskRatings> implements ITaskRatingsService {

    @Autowired
    private ITasksService tasksService;

    @Autowired
    private ITaskApplicationsService taskApplicationsService;

    @Override
    public R<String> addRating(Long taskId, Long raterId, Long rateeId, Integer score, String comment) {
        if (score < 1 || score > 5) {
            return R.fail("评分必须在1-5之间");
        }

        Tasks task = tasksService.getById(taskId);
        if (task == null) {
            return R.fail("任务不存在");
        }

        // 只有任务完成(status=2)后才能评价
        if (task.getStatus() != 2) {
            return R.fail("任务尚未完成，无法评价");
        }

        // 验证评价者是任务发布者或被接受的申请者
        boolean isPublisher = task.getUserId().equals(raterId);
        boolean isAcceptedApplicant = taskApplicationsService.lambdaQuery()
                .eq(TaskApplications::getTaskId, taskId)
                .eq(TaskApplications::getUserId, raterId)
                .eq(TaskApplications::getStatus, 1)
                .count() > 0;

        if (!isPublisher && !isAcceptedApplicant) {
            return R.fail("无权限评价此任务");
        }

        // 防止重复评价
        boolean alreadyRated = this.lambdaQuery()
                .eq(TaskRatings::getTaskId, taskId)
                .eq(TaskRatings::getRaterId, raterId)
                .count() > 0;
        if (alreadyRated) {
            return R.fail("您已评价过该任务");
        }

        TaskRatings rating = new TaskRatings();
        rating.setTaskId(taskId);
        rating.setRaterId(raterId);
        rating.setRateeId(rateeId);
        rating.setScore(score);
        rating.setComment(comment);
        rating.setCreatedAt(LocalDateTime.now());
        this.save(rating);

        return R.ok("评价成功");
    }

    @Override
    public List<TaskRatings> getRatingsByTask(Long taskId) {
        return this.lambdaQuery()
                .eq(TaskRatings::getTaskId, taskId)
                .orderByDesc(TaskRatings::getCreatedAt)
                .list();
    }

    @Override
    public Double getAverageRating(Long userId) {
        LambdaQueryWrapper<TaskRatings> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(TaskRatings::getRateeId, userId);
        List<TaskRatings> ratings = this.list(wrapper);
        if (ratings.isEmpty()) {
            return null;
        }
        return ratings.stream()
                .mapToInt(TaskRatings::getScore)
                .average()
                .orElse(0.0);
    }
}
