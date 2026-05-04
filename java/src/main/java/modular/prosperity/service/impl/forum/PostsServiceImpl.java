// java
package modular.prosperity.service.impl.forum;

import com.baomidou.mybatisplus.core.toolkit.ObjectUtils;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.utils.RedisUtils;
import modular.prosperity.constant.wrapper.MyLambdaQueryWrapper;
import modular.prosperity.controller.forum.param.PostsSearchParam;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.entity.users.Users;
import modular.prosperity.mapper.forum.PostsMapper;
import modular.prosperity.mapper.users.UsersMapper;
import modular.prosperity.service.forum.IPostsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@Service
public class PostsServiceImpl extends ServiceImpl<PostsMapper, Posts> implements IPostsService {

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private PostsMapper postsMapper;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    public Posts getPost(Long postId, Long userId) {
        // 先从 Redis 缓存查询
        String cacheKey = "post:info:" + postId;
        Object cached = redisUtils.get(cacheKey);
        if (cached instanceof Posts) {
            Posts cachedPost = (Posts) cached;
            // 同步 Redis 中的计数器
            syncRedisCounters(cachedPost);
            return cachedPost;
        }

        // 缓存未命中，查数据库
        Posts post = postsMapper.selectById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        // 写入 Redis 缓存，30 分钟过期
        redisUtils.set(cacheKey, post, 30, TimeUnit.MINUTES);

        // 同步 Redis 中的计数器
        syncRedisCounters(post);
        return post;
    }

    /**
     * 从 Redis 读取最新的点赞/收藏计数，覆盖 Posts 对象中的值
     */
    private void syncRedisCounters(Posts post) {
        Object likes = redisUtils.get("post:likes:" + post.getId());
        if (likes != null) {
            post.setLikes(Integer.parseInt(likes.toString()));
        }
        Object collects = redisUtils.get("post:collects:" + post.getId());
        if (collects != null) {
            post.setCollects(Integer.parseInt(collects.toString()));
        }
    }

    @Override
    public void deletePostById(Long postId, Long currentUserId) {
        // 1. 查询要操作的帖子是否存在
        Posts post = this.getById(postId); // getById 是 IService 提供的便捷方法
        if (post == null) {
            throw new RuntimeException("操作失败：帖子不存在或已被删除");
        }

        // 2. 查询当前操作者的身份信息
        Users currentUser = usersMapper.selectById(currentUserId);
        if (currentUser == null) {
            // 正常情况下，经过拦截器这一步不会发生
            throw new RuntimeException("操作失败：无法获取当前用户信息");
        }

        // 3. 【核心权限判断】
        Integer userRole = currentUser.getRole();

        // 检查是否是管理员(1)或超级管理员(2)
        boolean isAdmin = (userRole == 1 || userRole == 2);

        // 检查是否是帖子作者本人 (假设Posts实体中有authorId字段)
        // 注意：这里要用 .equals() 来比较 Long 类型，避免缓存问题
        boolean isOwner = Objects.equals(post.getUserId(), currentUserId);

        // 4. 根据判断结果执行操作
        if (isAdmin || isOwner) {
            // 权限验证通过，执行删除
            this.removeById(postId);
            // 删除缓存
            redisUtils.delete("post:info:" + postId);
            redisUtils.delete("post:likes:" + postId);
            redisUtils.delete("post:collects:" + postId);
        } else {
            // 改为抛出运行时异常，避免受检异常未声明的问题
            throw new RuntimeException("您没有权限执行此操作");
        }
    }

    @Override
    public void updatePost(Posts updatedPost, Long currentUserId) {
        // 1. 从传入的对象中获取帖子ID
        Long postId = updatedPost.getId();
        if (postId == null) {
            throw new RuntimeException("操作失败：未指定要修改的帖子ID");
        }

        // 2. 查询数据库中原始的帖子信息，特别是作者ID
        Posts originalPost = this.getById(postId);
        if (originalPost == null) {
            throw new RuntimeException("操作失败：帖子不存在或已被删除");
        }

        // 3. 【核心权限判断】
        boolean isOwner = Objects.equals(originalPost.getUserId(), currentUserId);
        Users currentUser = usersMapper.selectById(currentUserId);
        boolean isAdmin = currentUser != null && (currentUser.getRole() == 1 || currentUser.getRole() == 2);

        // 4. 根据判断结果执行操作
        if (isOwner || isAdmin) {
            // 权限验证通过，执行更新操作
            this.updateById(updatedPost);
            // 删除缓存，下次查询会重新加载
            redisUtils.delete("post:info:" + postId);
        } else {
            // 使用运行时异常，避免受检异常导致编译错误
            throw new RuntimeException("您只能修改自己发布的帖子");
        }
    }

    @Override
    public Page<Posts> selectPagePosts(PostsSearchParam param) {
        MyLambdaQueryWrapper<Posts> lambdaQueryWrapper = new MyLambdaQueryWrapper<>();

        // 精确匹配发布者
        lambdaQueryWrapper.eq(ObjectUtils.isNotEmpty(param.getUserId()), Posts::getUserId, param.getUserId());

        // 标题模糊匹配
        lambdaQueryWrapper.like(ObjectUtils.isNotEmpty(param.getTitle()), Posts::getTitle, param.getTitle());

        // tags 字段可能存储为 JSON 字符串，使用 like 做简单匹配
        lambdaQueryWrapper.like(ObjectUtils.isNotEmpty(param.getTags()), Posts::getTags, param.getTags());

        // 创建时间精确或按日期筛选（这里做精确匹配，若需范围请扩展）
        lambdaQueryWrapper.eq(ObjectUtils.isNotEmpty(param.getCreatedAt()), Posts::getCreatedAt, param.getCreatedAt());

        // 综合模糊搜索：在标题、内容、标签中查找
        lambdaQueryWrapper.and(ObjectUtils.isNotEmpty(param.getSearchParam()), wrapper -> {
            wrapper.like(Posts::getTitle, param.getSearchParam())
                    .or()
                    .like(Posts::getContent, param.getSearchParam())
                    .or()
                    .like(Posts::getTags, param.getSearchParam());
        });

        // 排序：按创建时间升降序（param.getIsAsc() == 1 为升序，否则降序）
        lambdaQueryWrapper.orderBy(true, Objects.equals(param.getIsAsc(), 1), Posts::getCreatedAt);

        // 执行分页查询并返回
        Page<Posts> page = postsMapper.selectPage(new Page<>(param.getCurrent(), param.getSize()), lambdaQueryWrapper);
        return page;
    }

    @Override
    public void updateCollectCount(Long postId, int count) {
        // 使用原子 SQL 更新，避免 read-modify-write 并发问题
        if (count > 0) {
            this.lambdaUpdate()
                    .eq(Posts::getId, postId)
                    .setSql("collects = collects + " + count)
                    .update();
        } else if (count < 0) {
            this.lambdaUpdate()
                    .eq(Posts::getId, postId)
                    .setSql("collects = GREATEST(collects + " + count + ", 0)")
                    .update();
        }
    }
}
