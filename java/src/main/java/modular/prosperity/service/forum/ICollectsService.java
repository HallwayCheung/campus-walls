package modular.prosperity.service.forum;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.controller.forum.param.CollectsSearchParam;
import modular.prosperity.entity.forum.Collects;
import com.baomidou.mybatisplus.extension.service.IService;
import modular.prosperity.entity.forum.Posts;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface ICollectsService extends IService<Collects> {

    /**
     * 新增收藏
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void addCollect(Long postId, Long userId);

    /**
     * 取消收藏
     * @param postId 帖子ID
     * @param userId 用户ID
     */
    void cancelCollect(Long postId, Long userId);

    /**
     * 分页查询我的收藏
     * @param param 查询参数
     * @return 帖子分页数据
     */
    Page<Posts> selectMyCollections(CollectsSearchParam param);

    /**
     * 通过收藏获取帖子详情
     * @param postId 帖子ID
     * @return 帖子详情
     */
    Posts getPostByCollect(Long postId);

}
