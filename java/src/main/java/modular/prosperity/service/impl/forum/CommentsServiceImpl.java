package modular.prosperity.service.impl.forum;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import modular.prosperity.controller.forum.param.CommentsVO;
import modular.prosperity.entity.forum.Comments;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.entity.users.Users;
import modular.prosperity.mapper.forum.CommentsMapper;
import modular.prosperity.mapper.users.UsersMapper;
import modular.prosperity.service.forum.ICommentsService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import modular.prosperity.service.forum.IPostsService;
import modular.prosperity.service.otherFunctions.INotificationsService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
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
public class CommentsServiceImpl extends ServiceImpl<CommentsMapper, Comments> implements ICommentsService {

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private IPostsService postsService;

    @Autowired
    private INotificationsService notificationsService;

    @Override
    public void addComment(Long postId, String content, Long parentId, Long currentUserId) {
        Comments comment = new Comments();
        comment.setPostId(postId);
        comment.setUserId(currentUserId);
        comment.setContent(content);
        comment.setParentId(parentId);
        comment.setCreatedAt(LocalDateTime.now());

        this.save(comment);

        // 通知帖子作者
        Posts post = postsService.getById(postId);
        if (post != null && !post.getUserId().equals(currentUserId)) {
            notificationsService.createNotification(
                    post.getUserId(), "COMMENT", postId, comment.getId(), null);
        }
    }

    @Override
    public void deleteComment(Long commentId, Long currentUserId) {
        // 查询要删除的评论
        Comments comment = this.getById(commentId);
        if (comment == null) {
            throw new RuntimeException("评论不存在或已被删除");
        }

        // 查询当前用户信息
        Users currentUser = usersMapper.selectById(currentUserId);
        if (currentUser == null) {
            throw new RuntimeException("无法获取当前用户信息");
        }

        // 权限判断：管理员或评论作者本人可以删除
        Integer userRole = currentUser.getRole();
        boolean isAdmin = (userRole == 1 || userRole == 2);
        boolean isOwner = Objects.equals(comment.getUserId(), currentUserId);

        if (isAdmin || isOwner) {
            // 删除该评论及其所有子评论
            this.deleteCommentAndChildren(commentId);
        } else {
            throw new RuntimeException("您没有权限删除此评论");
        }
    }

    @Override
    public List<CommentsVO> getCommentsByPostId(Long postId) {
        // 查询该帖子的所有评论
        LambdaQueryWrapper<Comments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comments::getPostId, postId)
                .orderByAsc(Comments::getCreatedAt);
        List<Comments> comments = this.list(wrapper);

        // 获取所有评论者的用户信息
        List<Long> userIds = comments.stream()
                .map(Comments::getUserId)
                .distinct()
                .collect(Collectors.toList());

        final Map<Long, String> userMap;
        if (!userIds.isEmpty()) {
            userMap = usersMapper.selectBatchIds(userIds)
                    .stream()
                    .collect(Collectors.toMap(Users::getId, Users::getNickname));
        } else {
            userMap = new java.util.HashMap<>();
        }

        // 转换为VO并构建树形结构
        List<CommentsVO> commentVOs = comments.stream()
                .map(comment -> {
                    CommentsVO vo = new CommentsVO();
                    BeanUtils.copyProperties(comment, vo);
                    vo.setUsername(userMap.get(comment.getUserId()));
                    return vo;
                })
                .collect(Collectors.toList());

        // 构建树形结构
        return buildCommentTree(commentVOs);
    }

    /**
     * 构建评论树形结构
     */
    private List<CommentsVO> buildCommentTree(List<CommentsVO> allComments) {
        Map<Long, List<CommentsVO>> parentMap = allComments.stream()
                .filter(comment -> comment.getParentId() != null)
                .collect(Collectors.groupingBy(CommentsVO::getParentId));

        // 为每个评论设置子评论
        allComments.forEach(comment ->
                comment.setChildren(parentMap.getOrDefault(comment.getId(), new ArrayList<>())));

        // 返回一级评论（parentId为null的评论）
        return allComments.stream()
                .filter(comment -> comment.getParentId() == null)
                .collect(Collectors.toList());
    }

    /**
     * 递归删除评论及其所有子评论
     */
    private void deleteCommentAndChildren(Long commentId) {
        // 查找所有子评论
        LambdaQueryWrapper<Comments> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Comments::getParentId, commentId);
        List<Comments> children = this.list(wrapper);

        // 递归删除子评论
        for (Comments child : children) {
            deleteCommentAndChildren(child.getId());
        }

        // 删除当前评论
        this.removeById(commentId);
    }

}
