package modular.prosperity.service.forum;

import modular.prosperity.controller.forum.param.CommentsVO;
import modular.prosperity.entity.forum.Comments;
import com.baomidou.mybatisplus.extension.service.IService;

import java.util.List;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface ICommentsService extends IService<Comments> {


    /**
     * 添加评论
     * @param postId 帖子ID
     * @param content 评论内容
     * @param parentId 父评论ID（一级评论时为null）
     * @param currentUserId 当前用户ID
     */
    void addComment(Long postId, String content, Long parentId, Long currentUserId);

    /**
     * 删除评论（支持权限校验）
     * @param commentId 评论ID
     * @param currentUserId 当前用户ID
     */
    void deleteComment(Long commentId, Long currentUserId);

    /**
     * 获取帖子的所有评论（树形结构）
     * @param postId 帖子ID
     * @return 评论树形结构列表
     */
    List<CommentsVO> getCommentsByPostId(Long postId);

}
