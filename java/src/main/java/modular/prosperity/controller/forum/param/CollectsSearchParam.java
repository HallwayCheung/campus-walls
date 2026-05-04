package modular.prosperity.controller.forum.param;

import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.Data;
import modular.prosperity.constant.responseparam.PageBaseSearchParam;


@Data
@ApiModel(value = "收藏搜索参数")
public class CollectsSearchParam extends PageBaseSearchParam {

    @ApiModelProperty(value = "用户ID", hidden = true) // 该字段由后端自动填充，对前端隐藏
    private Long userId;
}
