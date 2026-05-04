package modular.prosperity.service.impl.forum;

import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.RedisUtils;
import modular.prosperity.entity.forum.Likes;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.mapper.forum.LikesMapper;
import modular.prosperity.service.forum.ILikesService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import modular.prosperity.service.forum.IPostsService;
import modular.prosperity.service.otherFunctions.INotificationsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class LikesServiceImpl extends ServiceImpl<LikesMapper, Likes> implements ILikesService {

    @Autowired
    private IPostsService postsService;

    @Autowired
    private INotificationsService notificationsService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public R<String> like(Long postId, Long userId) {
        boolean alreadyLiked = this.lambdaQuery()
                .eq(Likes::getPostId, postId)
                .eq(Likes::getUserId, userId)
                .count() > 0;

        if (alreadyLiked) {
            return R.fail("您已点赞，无法重复点赞");
        }

        Likes like = new Likes();
        like.setPostId(postId);
        like.setUserId(userId);
        like.setCreatedAt(LocalDateTime.now());
        this.save(like);

        // 更新帖子点赞数
        postsService.lambdaUpdate()
                .eq(Posts::getId, postId)
                .setSql("likes = likes + 1")
                .update();

        // Redis 原子递增计数器
        redisUtils.incr("post:likes:" + postId, 1);

        // 通知帖子作者
        Posts post = postsService.getById(postId);
        if (post != null && !post.getUserId().equals(userId)) {
            notificationsService.createNotification(
                    post.getUserId(), "LIKE", postId, null, null);
        }

        return R.ok("点赞成功");
    }


    @Override
    public R<String> unlike(Long postId, Long userId) {
        Likes like = this.lambdaQuery()
                .eq(Likes::getPostId, postId)
                .eq(Likes::getUserId, userId)
                .one();

        if (like == null) {
            return R.fail("您尚未点赞，无法取消点赞");
        }

        this.removeById(like.getId());

        // 更新帖子点赞数
        postsService.lambdaUpdate()
                .eq(Posts::getId, postId)
                .setSql("likes = likes - 1")
                .update();

        // Redis 原子递减计数器
        redisUtils.decr("post:likes:" + postId, 1);

        return R.ok("取消点赞成功");
    }


}
