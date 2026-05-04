package modular.prosperity.service.impl.otherFunctions;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.controller.otherFunctions.param.EventsSearchParam;
import modular.prosperity.entity.otherFunctions.Events;
import modular.prosperity.mapper.otherFunctions.EventsMapper;
import modular.prosperity.service.otherFunctions.IEventsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@Service
public class EventsServiceImpl extends ServiceImpl<EventsMapper, Events> implements IEventsService {


    @Override
    public Page<Events> searchEvents(EventsSearchParam param) {
        LambdaQueryWrapper<Events> wrapper = new LambdaQueryWrapper<>();
        wrapper.like(param.getTitle() != null, Events::getTitle, param.getTitle())
                .like(param.getLocation() != null, Events::getLocation, param.getLocation())
                .eq(param.getDate() != null, Events::getDate, param.getDate())
                .and(param.getSearchParam() != null, w -> w
                        .like(Events::getTitle, param.getSearchParam())
                        .or().like(Events::getLocation, param.getSearchParam()));
        return this.page(new Page<>(param.getCurrent(), param.getSize()), wrapper);
    }

}
