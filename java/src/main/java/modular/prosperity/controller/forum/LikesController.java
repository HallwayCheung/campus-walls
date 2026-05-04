package modular.prosperity.controller.forum;


import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.service.forum.ILikesService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/likes")
@Api(tags = {"点赞"})
public class LikesController {

    @Autowired
    private ILikesService likesService;

    @PostMapping("/like")
    @ApiOperation("用户点赞")
    @RequiresRole(0)
    public R<String> like(@RequestParam Long postId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (userId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        return likesService.like(postId, userId);
    }

    @PostMapping("/unlike")
    @ApiOperation("取消点赞")
    @RequiresRole(0)
    public R<String> unlike(@RequestParam Long postId) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (userId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        return likesService.unlike(postId, userId);
    }

}
