package modular.prosperity.service.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.controller.otherFunctions.param.EventsSearchParam;
import modular.prosperity.entity.otherFunctions.Events;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface IEventsService extends IService<Events> {

    /**
     * 分页搜索事件
     *
     * @param param 搜索参数
     * @return 分页结果
     */
    Page<Events> searchEvents(EventsSearchParam param);
}
