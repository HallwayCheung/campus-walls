package modular.prosperity.service.otherFunctions;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.entity.otherFunctions.Notifications;
import com.baomidou.mybatisplus.extension.service.IService;

public interface INotificationsService extends IService<Notifications> {

    void createNotification(Long userId, String type, Long postId, Long commentId, Long taskId);

    Page<Notifications> getUserNotifications(Long userId, PageBaseSearchParam param);

    void markAsRead(Long notificationId, Long userId);

    void markAllRead(Long userId);

    int getUnreadCount(Long userId);
}
