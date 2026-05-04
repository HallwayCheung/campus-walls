package modular.prosperity.service.impl.forum;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.constant.utils.RedisUtils;
import modular.prosperity.controller.forum.param.CollectsSearchParam;
import modular.prosperity.entity.forum.Collects;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.mapper.forum.CollectsMapper;
import modular.prosperity.service.forum.ICollectsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import modular.prosperity.service.forum.IPostsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.CollectionUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@Service
public class CollectsServiceImpl extends ServiceImpl<CollectsMapper, Collects> implements ICollectsService {

    @Autowired
    private IPostsService postsService;

    @Autowired
    private RedisUtils redisUtils;

    @Override
    @Transactional // 开启事务，确保收藏记录和帖子收藏数的一致性
    public void addCollect(Long postId, Long userId) {
        // 1. 检查帖子是否存在
        Posts post = postsService.getById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }

        // 2. 检查是否已收藏
        LambdaQueryWrapper<Collects> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collects::getPostId, postId).eq(Collects::getUserId, userId);
        if (this.count(queryWrapper) > 0) {
            throw new RuntimeException("您已收藏该帖子，请勿重复收藏");
        }

        // 3. 新增收藏记录
        Collects newCollect = new Collects();
        newCollect.setPostId(postId);
        newCollect.setUserId(userId);
        newCollect.setCreatedAt(LocalDateTime.now());
        this.save(newCollect);

        // 4. 帖子收藏数+1
        postsService.updateCollectCount(postId, 1);

        // Redis 原子递增计数器
        redisUtils.incr("post:collects:" + postId, 1);
    }

    @Override
    @Transactional // 开启事务
    public void cancelCollect(Long postId, Long userId) {
        // 1. 查找收藏记录
        LambdaQueryWrapper<Collects> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Collects::getPostId, postId).eq(Collects::getUserId, userId);
        Collects collect = this.getOne(queryWrapper);

        // 2. 如果记录不存在，则无法取消
        if (collect == null) {
            throw new RuntimeException("您还未收藏该帖子");
        }

        // 3. 删除收藏记录
        this.removeById(collect.getId());

        // 4. 帖子收藏数-1
        postsService.updateCollectCount(postId, -1);

        // Redis 原子递减计数器
        redisUtils.decr("post:collects:" + postId, 1);
    }

    @Override
    public Page<Posts> selectMyCollections(CollectsSearchParam param) {
        // 修复：分页参数应为 getCurrent() 和 getSize()
        Page<Posts> page = new Page<>(param.getCurrent(), param.getSize());

        // 1. 根据 userId 查询所有收藏记录的 postId
        LambdaQueryWrapper<Collects> collectsWrapper = new LambdaQueryWrapper<>();
        collectsWrapper.eq(Collects::getUserId, param.getUserId())
                .select(Collects::getPostId) // 只查询 postId 字段，提高效率
                .orderByDesc(Collects::getCreatedAt); // 按收藏时间倒序

        List<Collects> collects = this.list(collectsWrapper);

        // 如果没有收藏，直接返回空的分页结果
        if (CollectionUtils.isEmpty(collects)) {
            return page;
        }

        // 提取 postId 列表
        List<Long> postIds = collects.stream().map(Collects::getPostId).collect(Collectors.toList());

        // 2. 使用 postId 列表查询帖子信息并分页
        LambdaQueryWrapper<Posts> postsWrapper = new LambdaQueryWrapper<>();
        postsWrapper.in(Posts::getId, postIds);
        // 修改：只查询需要的字段：id, title, tags, likes, content
        postsWrapper.select(Posts.class, info ->
                "id".equals(info.getProperty()) ||
                        "title".equals(info.getProperty()) ||
                        "tags".equals(info.getProperty()) ||
                        "likes".equals(info.getProperty()) ||
                        "content".equals(info.getProperty())
        );

        return postsService.page(page, postsWrapper);
    }


    @Override
    public Posts getPostByCollect(Long postId) {
        Posts post = postsService.getById(postId);
        if (post == null) {
            throw new RuntimeException("帖子不存在");
        }
        return post;
    }

}
