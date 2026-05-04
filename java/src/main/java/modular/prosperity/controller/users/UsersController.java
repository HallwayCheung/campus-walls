package modular.prosperity.controller.users;

import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import lombok.extern.slf4j.Slf4j;
import modular.prosperity.constant.annotation.RequiresRole;
import modular.prosperity.constant.responseparam.R;
import modular.prosperity.constant.utils.PermissionInterceptor;
import modular.prosperity.controller.users.param.LoginRequest;
import modular.prosperity.controller.users.param.RegisterRequest;
import modular.prosperity.controller.users.param.WeChatLoginRequest;
import modular.prosperity.service.users.IUsersService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.Collections;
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
@Slf4j
@RequestMapping("/users")
@Api(tags = {"用户"})
public class UsersController {

    @Autowired
    private IUsersService usersService;


    @PostMapping("/register")
    @ApiOperation("用户注册")
    public R<String> register(@RequestBody RegisterRequest req) {
        usersService.register(req.getUsername(), req.getPassword());
        return R.ok("注册成功");
    }

    @PostMapping("/login")
    @ApiOperation("用户登录")
    public R<String> login(@RequestBody LoginRequest req) {
        String token = usersService.login(req.getUsername(), req.getPassword());
        return R.ok(token);
    }

    @PostMapping("/loginWechat")
    @ApiOperation("微信登录")
    public R<String> loginWechat(@RequestBody WeChatLoginRequest request) {
        String token = usersService.wechatLogin(request.getCode());
        return R.ok(token);
    }

    @PostMapping("/logout")
    @RequiresRole(0)
    @ApiOperation("用户登出")
    public R<String> logout(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        if (token == null) {
            return R.fail("未获取到 token");
        }
        usersService.logout(token);
        return R.ok("登出成功");
    }

    @GetMapping("/getUser")
    @RequiresRole(0) // 必须登录才能查看用户信息
    @ApiOperation("查看单个用户信息（本人可见全部，其他人可见部分）")
    public R<Object> getUser(@RequestParam Long targetUserId) {
        // 从服务层解析当前操作者的用户ID（例如从 token 或 SecurityContext）
        Long currentUserId = PermissionInterceptor.USER_ID_HOLDER.get();

        Object userProfile = usersService.getUserProfileById(targetUserId, currentUserId);

        if (userProfile == null) {
            return R.fail("用户不存在");
        }

        return R.ok(userProfile);
    }

    @PostMapping("/banUser")
    @RequiresRole(1) // 只有一级管理员及以上可以访问
    @ApiOperation("封禁用户（仅一级管理员及以上封禁普通用户）")
    public R<String> banUser(@RequestParam Long targetUserId) {
        Long operatorId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (operatorId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        try {
            boolean ok = usersService.banUser(targetUserId, operatorId);
            if (ok) {
                return R.ok("封禁成功");
            } else {
                return R.fail("封禁失败");
            }
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            log.error("banUser 异常", e);
            return R.fail("封禁时发生错误");
        }
    }

    @PostMapping("/unbanUser")
    @RequiresRole(1) // 只有一级管理员及以上可以访问
    @ApiOperation("解封用户（仅一级管理员及以上解封被封禁用户）")
    public R<String> unbanUser(@RequestParam Long targetUserId) {
        Long operatorId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (operatorId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        try {
            boolean ok = usersService.unbanUser(targetUserId, operatorId);
            if (ok) {
                return R.ok("解封成功");
            } else {
                return R.fail("解封失败");
            }
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            log.error("unbanUser 异常", e);
            return R.fail("解封时发生错误");
        }
    }

    @PostMapping("/promoteToAdmin")
    @RequiresRole(2) // 最低为二级管理员（可视为最小级别限制），服务层会严格检查为 role == 2
    @ApiOperation("提升普通用户为一级管理员（仅二级管理员可操作，目标必须为 role=0）")
    public R<String> promoteToAdmin(@RequestParam Long targetUserId) {
        Long operatorId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (operatorId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        try {
            boolean ok = usersService.promoteToAdmin(targetUserId, operatorId);
            if (ok) {
                return R.ok("提升成功");
            } else {
                return R.fail("提升失败");
            }
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            log.error("promoteToAdmin 异常", e);
            return R.fail("提升时发生错误");
        }
    }

    @PostMapping("/demoteAdmin")
    @RequiresRole(2)
    @ApiOperation("取消一级管理员（仅二级管理员可操作，目标必须为 role=1）")
    public R<String> demoteAdmin(@RequestParam Long targetUserId) {
        Long operatorId = PermissionInterceptor.USER_ID_HOLDER.get();
        if (operatorId == null) {
            return R.fail("未获取到当前登录用户，请登录后重试");
        }
        try {
            boolean ok = usersService.demoteAdmin(targetUserId, operatorId);
            if (ok) {
                return R.ok("取消成功");
            } else {
                return R.fail("取消失败");
            }
        } catch (RuntimeException e) {
            return R.fail(e.getMessage());
        } catch (Exception e) {
            log.error("demoteAdmin 异常", e);
            return R.fail("取消时发生错误");
        }
    }


}
