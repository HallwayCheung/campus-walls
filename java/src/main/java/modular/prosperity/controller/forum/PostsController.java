package modular.prosperity.controller.forum;


import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.PageBaseReturnParam;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.forum.param.PostsSearchParam;
import modular.prosperity.entity.forum.Posts;
import modular.prosperity.service.forum.IPostsService;
import modular.prosperity.service.otherFunctions.IPointsService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;


/**
 * <p>
 *  前端控制器
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
@RestController
@RequestMapping("/posts")
@Api(tags = {"帖子"})
public class PostsController {

    @Autowired
    private IPostsService postsService;

    @Autowired
    private IPointsService pointsService;


    @PostMapping("/addNewPost")
    @ApiOperation("新增帖子")
    @RequiresRole(0)
    public R<Boolean> addNewPost(@RequestBody Posts posts) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        boolean isNew = (posts.getId() == null);
        LocalDateTime now = LocalDateTime.now();
        if (isNew) {
            posts.setUserId(userId);
            posts.setLikes(0);
            posts.setCollects(0);
            posts.setCreatedAt(now);
            posts.setUpdatedAt(now);
        } else {
            posts.setUpdatedAt(now);
        }
        boolean result = postsService.saveOrUpdate(posts);
        if (result && isNew) {
            pointsService.addPoints(userId, 10, "POST");
        }
        return R.ok(result);
    }

    @GetMapping("/getOnePost")
    @ApiOperation("查看单个帖子内容")
    public  R<Posts> getOnePost(@RequestParam Long id) {
        Long userId = PermissionInterceptor.USER_ID_HOLDER.get();
        Posts post = postsService.getPost(id, userId);
        return R.ok(post);
    }

    @PostMapping("/removePost")
    @ApiOperation("单选删除帖子")
    @RequiresRole(0)
    public R<String> removePost(@RequestParam Long id) {
        // 1. 从 ThreadLocal 获取当前操作者的用户ID
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();
        // 2. 调用 Service 层的新方法，将帖子ID和操作者ID都传过去
        postsService.deletePostById(id, currentUserId);

        return R.ok("删除成功"); // 返回简单的成功信息
    }


    @PostMapping("/updatePosts")
    @ApiOperation("编辑帖子内容")
    // 1. 设置准入门槛：必须是登录用户
    @RequiresRole(0)
    public R<String> updatePosts(@RequestBody Posts posts) { // 传入的 Posts 对象包含了要修改的帖子的id和新内容
        // 2. 从 ThreadLocal 获取当前操作者的用户ID
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();

        // 3. 调用 Service 层的新方法，进行带权限的更新
        postsService.updatePost(posts, currentUserId);

        return R.ok("更新成功");
    }

    @PostMapping("/selectPagePosts")
    @ApiOperation("分页查询帖子")
    public R<PageBaseReturnParam<Posts>> selectPagePosts(@RequestBody PostsSearchParam param){
        Page<Posts> page = postsService.selectPagePosts(param);
        PageBaseReturnParam<Posts> p=PageBaseReturnParam.ok(page);
        return R.page(p);
    }




}
