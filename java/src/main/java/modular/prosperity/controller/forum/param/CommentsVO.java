package modular.prosperity.controller.forum.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import java.time.LocalDateTime;
import java.util.List;

@Data
public class CommentsVO {

    @ApiModelProperty("评论ID")
    private Long id;

    @ApiModelProperty("帖子ID")
    private Long postId;

    @ApiModelProperty("评论者ID")
    private Long userId;

    @ApiModelProperty("评论者用户名")
    private String username;

    @ApiModelProperty("评论内容")
    private String content;

    @ApiModelProperty("父评论ID")
    private Long parentId;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("子评论列表")
    private List<CommentsVO> children;
}