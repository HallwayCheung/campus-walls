package modular.prosperity.service.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.entity.otherFunctions.Points;
import com.baomidou.mybatisplus.extension.service.IService;

public interface IPointsService extends IService<Points> {

    void addPoints(Long userId, Integer amount, String source);

    Integer getTotalPoints(Long userId);

    Page<Points> getUserPointsRecords(Long userId, PageBaseSearchParam param);
}
