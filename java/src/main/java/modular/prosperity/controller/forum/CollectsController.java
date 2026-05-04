package modular.prosperity.controller.forum;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.forum.param.CollectsSearchParam;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.service.forum.ICollectsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/collects")
@Api(tags = {"收藏"})
public class CollectsController {

    @Autowired
    private ICollectsService collectsService;

    @PostMapping("/add")
    @ApiOperation("新增收藏")
    @RequiresRole(0)
    public R<String> addCollect(@RequestParam Long postId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        collectsService.addCollect(postId, userId);
        return R.ok("收藏成功");
    }

    @PostMapping("/cancel")
    @ApiOperation("取消收藏")
    @RequiresRole(0)
    public R<String> cancelCollect(@RequestParam Long postId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        collectsService.cancelCollect(postId, userId);
        return R.ok("取消收藏成功");
    }

    @PostMapping("/myCollections")
    @ApiOperation("个人收藏展示（分页）")
    @RequiresRole(0)
    public R<PageBaseReturnParam<Posts>> getMyCollections(@RequestBody CollectsSearchParam param) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        param.setUserId(userId); // 将当前用户ID设置到查询参数中
        Page<Posts> page = collectsService.selectMyCollections(param);
        PageBaseReturnParam<Posts> p = PageBaseReturnParam.ok(page);
        return R.page(p);
    }

    @GetMapping("/getPostByCollect")
    @ApiOperation("通过收藏查看帖子详情")
    public R<Posts> getPostByCollect(@RequestParam Long postId) {
        Posts post = collectsService.getPostByCollect(postId);
        return R.ok(post);
    }

}
