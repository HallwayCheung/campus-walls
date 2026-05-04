package modular.prosperity.service.users;

import modular.prosperity.entity.users.Users;
import com.baomidou.mybatisplus.extension.service.IService;


/**
 * <p>
 *  服务类
 * </p>
 *
 * @author HallwayCheung
 * @since 2025-05-16
 */
public interface IUsersService extends IService<Users> {

    /**
     * 用户注册
     * @param username 用户名
     * @param password 密码
     */
    void register(String username, String password);

    /**
     * 用户登录
     * @param username 用户名
     * @param password 密码
     * @return 登录成功后生成的 JWT Token
     */
    String login(String username, String password);

    /**
     * 微信登录
     * @param code 小程序端 wx.login() 获取的临时凭证
     * @return 登录成功后生成的 JWT Token
     */
    String wechatLogin(String code);

    /**
     * 根据ID获取用户资料，并根据权限返回不同视图
     * @param targetUserId 目标用户的ID
     * @param currentUserId 当前操作者的ID
     * @return UserPublicVO 或 UserPrivateVO
     */
    Object getUserProfileById(Long targetUserId, Long currentUserId);

    /**
     * 封禁用户（将 role 从 0 变为 -1）
     * @param targetUserId 目标用户ID
     * @param operatorUserId 操作者用户ID（必须为 role >= 1）
     * @return 封禁成功返回 true，否则返回 false 或抛出异常说明原因
     */
    boolean banUser(Long targetUserId, Long operatorUserId);

    /**
     * 解封用户（仅一级管理员及以上可以解封，目标用户必须为 role = -1）
     */
    boolean unbanUser(Long targetUserId, Long operatorUserId);

    /**
     * 将普通用户（role = 0）提升为一级管理员（role = 1）
     * 仅二级管理员（operator role == 2）可执行
     */
    boolean promoteToAdmin(Long targetUserId, Long operatorUserId);

    /**
     * 取消一级管理员（将 role = 1 设为 0）
     * 仅二级管理员（operator role == 2）可执行
     */
    boolean demoteAdmin(Long targetUserId, Long operatorUserId);

    /**
     * 用户登出，将 token 加入黑名单
     * @param token 当前 JWT token
     */
    void logout(String token);
}
