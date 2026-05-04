package modular.prosperity.controller.forum;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.forum.param.CommentsParam;
import modular.prosperity.controller.forum.param.CommentsVO;
import modular.prosperity.service.forum.ICommentsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/comments")
@Api(tags = {"评论"})
public class CommentsController {

    @Autowired
    private ICommentsService commentsService;

    @PostMapping("/addComment")
    @ApiOperation("添加评论")
    @RequiresRole(0)
    public R<String> addComment(@RequestBody CommentsParam param) {
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        commentsService.addComment(param.getPostId(), param.getContent(),
                param.getParentId(), currentUserId);
        return R.ok("评论成功");
    }

    @PostMapping("/deleteComment")
    @ApiOperation("删除评论")
    @RequiresRole(0)
    public R<String> deleteComment(@RequestParam Long commentId) {
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        commentsService.deleteComment(commentId, currentUserId);
        return R.ok("删除成功");
    }

    @GetMapping("/getComments")
    @ApiOperation("获取帖子评论列表")
    public R<List<CommentsVO>> getComments(@RequestParam Long postId) {
        List<CommentsVO> comments = commentsService.getCommentsByPostId(postId);
        return R.ok(comments);
    }


}
