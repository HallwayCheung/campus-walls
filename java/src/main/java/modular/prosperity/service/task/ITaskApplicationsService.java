package modular.prosperity.service.task;

import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.task.TaskApplications;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface ITaskApplicationsService extends IService<TaskApplications> {

    R<String> applyForTask(TaskApplications application);


    R<List<TaskApplications>> getApplicationsByTask(Long taskId, Long userId);


    R<String> deleteApplication(Long applicationId, Long userId);

}
