package modular.prosperity.controller.forum.param;

import io.swagger.annotations.ApiModelProperty;
import lombok.Data;

@Data
public class CommentsParam {

    @ApiModelProperty("帖子ID")
    private Long postId;

    @ApiModelProperty("评论内容")
    private String content;

    @ApiModelProperty("父评论ID（一级评论时为null）")
    private Long parentId;
}