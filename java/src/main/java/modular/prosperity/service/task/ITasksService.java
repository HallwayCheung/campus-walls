package modular.prosperity.service.task;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.controller.task.param.TasksSearchParam;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.entity.task.Tasks;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface ITasksService extends IService<Tasks> {

    Tasks getTask(Long id, Long userId);

    /**
     * 分页查询任务
     * @param param
     * @return
     */
    Page<Tasks> selectPageTasks(TasksSearchParam param);


    R<String> manageApplication(Long applicationId, Integer action, Long userId);


    R<String> markTaskComplete(Long taskId, Long userId);


    R<String> cancelTask(Long taskId, Long userId);

}
