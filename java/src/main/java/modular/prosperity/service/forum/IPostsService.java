package modular.prosperity.service.forum;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import modular.prosperity.controller.forum.param.PostsSearchParam;
import modular.prosperity.entity.forum.Posts;
import com.baomidou.mybatisplus.extension.service.IService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface IPostsService extends IService<Posts> {

    Posts getPost(Long postId, Long userId);

    /**
     * 根据ID删除帖子，并进行权限校验
     * @param postId 要删除的帖子ID
     * @param currentUserId 当前操作者的ID
     */
    void deletePostById(Long postId, Long currentUserId);

    /**
     * 更新帖子内容，并进行严格的作者权限校验
     * @param updatedPost 包含帖子ID和要更新内容的帖子对象
     * @param currentUserId 当前操作者的ID
     */
    void updatePost(Posts updatedPost, Long currentUserId);


    /**
     * 分页查询帖子
     * @param param
     * @return
     */
    Page<Posts> selectPagePosts(PostsSearchParam param);

    /**
     * 更新帖子收藏数
     * @param postId 帖子ID
     * @param count 要增加或减少的数量（+1 或 -1）
     */
    void updateCollectCount(Long postId, int count);

}
