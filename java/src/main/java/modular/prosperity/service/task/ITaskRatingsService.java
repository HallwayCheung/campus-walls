package modular.prosperity.service.task;

import modular.prosperity.constant.responseparam.R;
import modular.prosperity.entity.task.TaskRatings;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

public interface ITaskRatingsService extends IService<TaskRatings> {

    R<String> addRating(Long taskId, Long raterId, Long rateeId, Integer score, String comment);

    List<TaskRatings> getRatingsByTask(Long taskId);

    Double getAverageRating(Long userId);
}
