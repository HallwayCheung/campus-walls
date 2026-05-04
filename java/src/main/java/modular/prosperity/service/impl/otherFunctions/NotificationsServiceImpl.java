package modular.prosperity.service.impl.otherFunctions;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;
import modular.prosperity.entity.otherFunctions.Notifications;
import modular.prosperity.mapper.otherFunctions.NotificationsMapper;
import modular.prosperity.service.otherFunctions.INotificationsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationsServiceImpl extends ServiceImpl<NotificationsMapper, Notifications> implements INotificationsService {

    @Override
    public void createNotification(Long userId, String type, Long postId, Long commentId, Long taskId) {
        Notifications notification = new Notifications();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setPostId(postId);
        notification.setCommentId(commentId);
        notification.setTaskId(taskId);
        notification.setIsRead(false);
        notification.setCreatedAt(LocalDateTime.now());
        this.save(notification);
    }

    @Override
    public Page<Notifications> getUserNotifications(Long userId, PageBaseSearchParam param) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserId, userId)
                .orderByDesc(Notifications::getCreatedAt);
        return this.page(new Page<>(param.getCurrent(), param.getSize()), wrapper);
    }

    @Override
    public void markAsRead(Long notificationId, Long userId) {
        Notifications notification = this.getById(notificationId);
        if (notification != null && notification.getUserId().equals(userId)) {
            notification.setIsRead(true);
            this.updateById(notification);
        }
    }

    @Override
    public void markAllRead(Long userId) {
        this.lambdaUpdate()
                .eq(Notifications::getUserId, userId)
                .eq(Notifications::getIsRead, false)
                .set(Notifications::getIsRead, true)
                .update();
    }

    @Override
    public int getUnreadCount(Long userId) {
        LambdaQueryWrapper<Notifications> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notifications::getUserId, userId)
                .eq(Notifications::getIsRead, false);
        return (int) this.count(wrapper);
    }
}
