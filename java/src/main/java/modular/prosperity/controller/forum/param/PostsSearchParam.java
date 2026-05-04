package modular.prosperity.controller.forum.param;

import com.baomidou.mybatisplus.annotation.TableField;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;

import java.time.LocalDateTime;

@Data
@Accessors(chain = true)
@EqualsAndHashCode(callSuper = false)
public class PostsSearchParam extends PageBaseSearchParam {

    @ApiModelProperty("发布者ID")
    private Long userId;

    @ApiModelProperty("帖子标题")
    private String title;

    @ApiModelProperty("标签（如[\"吐槽\",\"求助\"]）")
    private String tags;

    @ApiModelProperty("创建时间")
    private LocalDateTime createdAt;

    @ApiModelProperty("模糊搜索传入参数")
    private String searchParam;

}
