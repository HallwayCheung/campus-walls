package modular.prosperity.controller.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.entity.otherFunctions.Notifications;
import modular.prosperity.service.otherFunctions.INotificationsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/notifications")
@Api(tags = {"通知"})
public class NotificationsController {

    @Autowired
    private INotificationsService notificationsService;

    @PostMapping("/list")
    @ApiOperation("分页获取我的通知")
    @RequiresRole(0)
    public R<PageBaseReturnParam<Notifications>> list(@RequestBody(required=false) PageBaseSearchParam param) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (param == null) {
            param = new PageBaseSearchParam();
        }
        Page<Notifications> page = notificationsService.getUserNotifications(userId, param);
        return R.page(PageBaseReturnParam.ok(page));
    }

    @PostMapping("/read")
    @ApiOperation("标记单条通知已读")
    @RequiresRole(0)
    public R<String> markAsRead(@RequestParam Long id) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        notificationsService.markAsRead(id, userId);
        return R.ok("已标记为已读");
    }

    @PostMapping("/readAll")
    @ApiOperation("全部标记已读")
    @RequiresRole(0)
    public R<String> markAllRead() {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        notificationsService.markAllRead(userId);
        return R.ok("全部已读");
    }

    @GetMapping("/unreadCount")
    @ApiOperation("获取未读通知数")
    @RequiresRole(0)
    public R<Integer> unreadCount() {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        int count = notificationsService.getUnreadCount(userId);
        return R.ok(count);
    }
}
