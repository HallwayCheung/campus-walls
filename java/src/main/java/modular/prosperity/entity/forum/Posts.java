package modular.prosperity.entity.forum;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.io.Serializable;
import java.time.LocalDateTime;
import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;
import lombok.experimental.Accessors;

/**
 * <p>
 * 
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@Getter
@Setter
@Accessors(chain = true)
@TableName("posts")
@ApiModel(value = "Posts对象", description = "")
public class Posts implements Serializable {

    private static final long serialVersionUID = 1L;

    @ApiModelProperty("主键，自增")
    @TableId(value = "id", type = IdType.AUTO)
    private Long id;

    @ApiModelProperty("发布者ID")
    @TableField("userId")
    private Long userId;

    @ApiModelProperty("帖子标题")
    @TableField("title")
    private String title;

    @ApiModelProperty("帖子内容")
    @TableField("content")
    private String content;

    @ApiModelProperty("标签（如[\"吐槽\",\"求助\"]）")
    @TableField("tags")
    private String tags;

    @ApiModelProperty("图片URL列表（腾讯云COS）")
    @TableField("images")
    private String images;

    @ApiModelProperty("视频URL列表（腾讯云COS）")
    @TableField("videos")
    private String videos;

    @ApiModelProperty("点赞数")
    @TableField("likes")
    private Integer likes;

    @ApiModelProperty("收藏数")
    @TableField("collects")
    private Integer collects;

    @ApiModelProperty("创建时间")
    @TableField("createdAt")
    private LocalDateTime createdAt;

    @ApiModelProperty("更新时间")
    @TableField("updatedAt")
    private LocalDateTime updatedAt;


}
