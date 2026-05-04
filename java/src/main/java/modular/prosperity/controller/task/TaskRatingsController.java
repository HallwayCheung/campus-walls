package modular.prosperity.controller.task;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.entity.task.TaskRatings;
import modular.prosperity.service.task.ITaskRatingsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/task-ratings")
@Api(tags = {"任务评价"})
public class TaskRatingsController {

    @Autowired
    private ITaskRatingsService taskRatingsService;

    @PostMapping("/add")
    @ApiOperation("提交任务评价")
    @RequiresRole(0)
    public R<String> addRating(@RequestBody Map<String, Object> params) {
        Long raterId = PermissionInterceptor.USER_ID_HOLDER.get();
        Long taskId = Long.valueOf(params.get("taskId").toString());
        Long rateeId = Long.valueOf(params.get("rateeId").toString());
        Integer score = Integer.valueOf(params.get("score").toString());
        String comment = (String) params.get("comment");

        return taskRatingsService.addRating(taskId, raterId, rateeId, score, comment);
    }

    @GetMapping("/task")
    @ApiOperation("查看某任务的评价列表")
    public R<List<TaskRatings>> getRatingsByTask(@RequestParam Long taskId) {
        List<TaskRatings> ratings = taskRatingsService.getRatingsByTask(taskId);
        return R.ok(ratings);
    }

    @GetMapping("/average")
    @ApiOperation("查看某用户平均评分")
    public R<Double> getAverageRating(@RequestParam Long userId) {
        Double average = taskRatingsService.getAverageRating(userId);
        return R.ok(average);
    }
}
