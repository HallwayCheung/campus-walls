package modular.prosperity.controller.otherFunctions;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.otherFunctions.param.EventsSearchParam;
import modular.prosperity.entity.otherFunctions.Events;
import modular.prosperity.service.otherFunctions.IEventsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/events")
@Api(tags = {"事件提醒"})
public class EventsController {

    @Autowired
    private IEventsService eventsService;

    @PostMapping("/addEvent")
    @ApiOperation("发布事件")
    @RequiresRole(1) // 限制 1 级管理员及以上权限
    public R<String> addEvent(@RequestBody Events event) {
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        event.setUserId(currentUserId);
        event.setCreatedAt(LocalDateTime.now());
        eventsService.save(event);
        return R.ok("事件发布成功");
    }

    @GetMapping("/getEvent")
    @ApiOperation("查看单个事件详情")
    public R<Events> getEvent(@RequestParam Long eventId) {
        Events event = eventsService.getById(eventId);
        if (event == null) {
            return R.fail("事件不存在");
        }
        return R.ok(event);
    }
    @PostMapping("/updateEvent")
    @ApiOperation("修改事件")
    @RequiresRole(0)
    public R<String> updateEvent(@RequestBody Events event) {
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        Events existingEvent = eventsService.getById(event.getId());
        if (existingEvent == null || !existingEvent.getUserId().equals(currentUserId)) {
            return R.fail("无权限修改此事件");
        }
        eventsService.updateById(event);
        return R.ok("事件修改成功");
    }

    @PostMapping("/deleteEvent")
    @ApiOperation("删除事件")
    @RequiresRole(0)
    public R<String> deleteEvent(@RequestParam Long eventId) {
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        Events event = eventsService.getById(eventId);
        if (event == null || !event.getUserId().equals(currentUserId)) {
            return R.fail("无权限删除此事件");
        }
        eventsService.removeById(eventId);
        return R.ok("事件删除成功");
    }

    @PostMapping("/selectPageEvents")
    @ApiOperation("分页查询事件")
    public R<PageBaseReturnParam<Events>> selectPageEvents(@RequestBody EventsSearchParam param) {
        Page<Events> page = eventsService.searchEvents(param);
        PageBaseReturnParam<Events> p = PageBaseReturnParam.ok(page);
        return R.page(p);
    }





}
