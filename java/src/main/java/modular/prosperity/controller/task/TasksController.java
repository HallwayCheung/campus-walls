package modular.prosperity.controller.task;


import cn.hutool.cron.task.Task;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.forum.param.PostsSearchParam;
import modular.prosperity.controller.task.param.TasksSearchParam;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.entity.task.Tasks;
import modular.prosperity.service.forum.IPostsService;
import modular.prosperity.service.task.ITasksService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/tasks")
@Api(tags = {"任务"})
public class TasksController {

    @Autowired
    private ITasksService tasksService;


    @PostMapping("/addNewTask")
    @ApiOperation("新增任务")
    @RequiresRole(0)
    public R<Boolean> addNewTask(@RequestBody Tasks task) {
        return R.ok(tasksService.saveOrUpdate(task));
    }

    @GetMapping("/getOneTask")
    @ApiOperation("查看单个任务内容")
    public  R<Tasks> getOneTask(@RequestParam Long id) {
        // 从 ThreadLocal 中获取当前登录用户的 ID
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();

        Map<String, Object> result = new HashMap<>();
        Tasks tasks = tasksService.getTask(id, userId);
        return R.ok(tasks);
    }

    @PostMapping("/selectPageTask")
    @ApiOperation("分页查询任务")
    public R<PageBaseReturnParam<Tasks>> selectPageTask(@RequestBody TasksSearchParam param){
        Page<Tasks> page = tasksService.selectPageTasks(param);
        PageBaseReturnParam<Tasks> p=PageBaseReturnParam.ok(page);
        return R.page(p);
    }

    @PostMapping("/manageApplication")
    @ApiOperation("发布者接受/拒绝任务申请")
    @RequiresRole(0)
    public R<String> manageApplication(@RequestParam Long applicationId, @RequestParam Integer action) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return tasksService.manageApplication(applicationId, action, userId);
    }

    @PostMapping("/markComplete")
    @ApiOperation("发布者标记任务完成")
    @RequiresRole(0)
    public R<String> markTaskComplete(@RequestParam Long taskId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return tasksService.markTaskComplete(taskId, userId);
    }

    @PostMapping("/cancelTask")
    @ApiOperation("发布者取消任务")
    @RequiresRole(0)
    public R<String> cancelTask(@RequestParam Long taskId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        return tasksService.cancelTask(taskId, userId);
    }




}
