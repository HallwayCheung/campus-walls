// java
package modular.prosperity.service.impl.users;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import lombok.extern.slf4j.Slf4j;
import modular.prosperity.controller.users.param.UserPrivateVO;
import modular.prosperity.controller.users.param.UserPublicVO;
import modular.prosperity.entity.users.Users;
import modular.prosperity.mapper.users.UsersMapper;
import modular.prosperity.service.users.IUsersService;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;
import modular.prosperity.constant.utils.JwtUtils;
import modular.prosperity.constant.utils.RedisUtils;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

@Slf4j
@Service
public class UsersServiceImpl extends ServiceImpl<UsersMapper, Users> implements IUsersService {

    @Autowired
    private UsersMapper usersMapper;

    @Autowired
    private JwtUtils jwtUtils;

    @Autowired
    private RestTemplate restTemplate;

    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Autowired
    private RedisUtils redisUtils;

    @Value("${wechat.appId}") private String appid;
    @Value("${wechat.secret}") private String secret;



    @Override
    public void register(String username, String password) {
        Users existingUser = usersMapper.selectOne(
                new LambdaQueryWrapper<Users>().eq(Users::getNickname, username)
        );
        if (existingUser != null) {
            throw new RuntimeException("用户名 '" + username + "' 已存在");
        }

        Users newUser = new Users();
        newUser.setNickname(username);
        newUser.setPassword(passwordEncoder.encode(password));
        newUser.setRole(0);
        newUser.setCreatedAt(LocalDateTime.now());

        usersMapper.insert(newUser);
    }

    @Override
    public String login(String username, String password) {
        Users user = usersMapper.selectOne(
                new LambdaQueryWrapper<Users>().eq(Users::getNickname, username)
        );

        if (user == null || !passwordEncoder.matches(password, user.getPassword())) {
            throw new RuntimeException("用户名或密码错误");
        }

        String token = jwtUtils.generateToken(user.getId());
        // 将 token 存入 Redis，TTL 24 小时
        redisUtils.set("token:login:" + user.getId(), token, 24, TimeUnit.HOURS);
        return token;
    }

    @Override
    public String wechatLogin(String code) {
        // 1. 构建请求URL
        String url = "https://api.weixin.qq.com/sns/jscode2session" +
                "?appid=" + appid +
                "&secret=" + secret +
                "&js_code=" + code +
                "&grant_type=authorization_code";

        // 2. 发起HTTP GET请求
        String responseStr = restTemplate.getForObject(url, String.class);
        JSONObject responseJson = JSON.parseObject(responseStr);

        // 3. 从微信服务器返回的数据中解析出 openid
        String openid = responseJson.getString("openid");
        if (openid == null) {
            // 如果 openid 为空，说明微信登录失败
            throw new RuntimeException("微信登录失败: " + responseJson.getString("errmsg"));
        }

        // 4. 根据 openid 查找或创建用户
        Users user = usersMapper.selectOne(new LambdaQueryWrapper<Users>().eq(Users::getOpenId, openid));

        if (user == null) {
            user = new Users();
            user.setOpenId(openid);
            user.setRole(0);
            user.setNickname("wx_" + openid.substring(0, 10));
            user.setCreatedAt(LocalDateTime.now());
            usersMapper.insert(user);
        }

        // 5. 【统一出口】为用户生成JWT Token
        String token = jwtUtils.generateToken(user.getId());
        // 将 token 存入 Redis，TTL 24 小时
        redisUtils.set("token:login:" + user.getId(), token, 24, TimeUnit.HOURS);
        return token;
    }

    @Override
    public void logout(String token) {
        // 计算 token 剩余有效时间（秒）
        long remainingSeconds = jwtUtils.getRemainingExpiration(token);
        if (remainingSeconds > 0) {
            // 将 token 加入黑名单
            redisUtils.set("token:blacklist:" + token, "1", remainingSeconds, TimeUnit.SECONDS);
        }
        // 获取 userId 并删除登录 token
        try {
            Long userId = jwtUtils.getUserIdFromToken(token);
            redisUtils.delete("token:login:" + userId);
        } catch (Exception e) {
            // token 解析失败不影响登出
            log.warn("登出时解析 token 失败: {}", e.getMessage());
        }
    }

    @Override
    public Object getUserProfileById(Long targetUserId, Long currentUserId) {
        // 1. 先从 Redis 缓存查询
        String cacheKey = "user:profile:" + targetUserId;
        Object cached = redisUtils.get(cacheKey);
        if (cached instanceof Users) {
            Users cachedUser = (Users) cached;
            return buildUserVO(cachedUser, targetUserId, currentUserId);
        }

        // 2. 缓存未命中，从数据库查询
        Users user = this.getById(targetUserId);
        if (user == null) {
            return null; // 用户不存在
        }
        // 3. 写入 Redis 缓存，30 分钟过期
        redisUtils.set(cacheKey, user, 30, TimeUnit.MINUTES);

        return buildUserVO(user, targetUserId, currentUserId);
    }

    private Object buildUserVO(Users user, Long targetUserId, Long currentUserId) {
        // 【核心】判断当前操作者是否是目标用户本人
        if (targetUserId.equals(currentUserId)) {
            // 是本人，返回私有视图
            UserPrivateVO privateVO = new UserPrivateVO();
            // 使用 BeanUtils.copyProperties 将 User 的属性快速拷贝到 VO
            BeanUtils.copyProperties(user, privateVO);
            // 这里可以处理一些特殊字段，比如密码字段绝对不能返回
            // privateVO.setPassword(null); // 如果VO里不小心定义了密码字段
            return privateVO;
        } else {
            // 是其他人（包括管理员），返回公开视图
            UserPublicVO publicVO = new UserPublicVO();
            BeanUtils.copyProperties(user, publicVO);
            return publicVO;
        }
    }

    @Override
    @Transactional
    public boolean banUser(Long targetUserId, Long operatorUserId) {
        if (operatorUserId == null) {
            throw new RuntimeException("未获取到操作者ID，无法执行封禁");
        }

        Users operator = usersMapper.selectById(operatorUserId);
        if (operator == null) {
            throw new RuntimeException("操作者不存在");
        }
        Integer operatorRole = operator.getRole();
        if (operatorRole == null || operatorRole < 1) {
            throw new RuntimeException("权限不足，只有一级管理员及以上可以封禁用户");
        }

        Users target = usersMapper.selectById(targetUserId);
        if (target == null) {
            throw new RuntimeException("目标用户不存在");
        }
        Integer targetRole = target.getRole();
        if (!Objects.equals(targetRole, 0)) {
            throw new RuntimeException("只能封禁 role 为 0 的普通用户");
        }

        target.setRole(-1);
        int rows = usersMapper.updateById(target);
        if (rows > 0) {
            redisUtils.delete("user:profile:" + targetUserId);
            log.info("用户封禁成功: operatorId={} targetId={}", operatorUserId, targetUserId);
            return true;
        } else {
            log.warn("用户封禁失败（数据库未更新）: operatorId={} targetId={}", operatorUserId, targetUserId);
            return false;
        }
    }

    @Override
    @Transactional
    public boolean unbanUser(Long targetUserId, Long operatorUserId) {
        if (operatorUserId == null) {
            throw new RuntimeException("未获取到操作者ID，无法执行解封");
        }

        Users operator = usersMapper.selectById(operatorUserId);
        if (operator == null) {
            throw new RuntimeException("操作者不存在");
        }
        Integer operatorRole = operator.getRole();
        if (operatorRole == null || operatorRole < 1) {
            throw new RuntimeException("权限不足，只有一级管理员及以上可以解封用户");
        }

        Users target = usersMapper.selectById(targetUserId);
        if (target == null) {
            throw new RuntimeException("目标用户不存在");
        }
        Integer targetRole = target.getRole();
        if (!Objects.equals(targetRole, -1)) {
            throw new RuntimeException("只能解封 role 为 -1 的用户");
        }

        target.setRole(0);
        int rows = usersMapper.updateById(target);
        if (rows > 0) {
            redisUtils.delete("user:profile:" + targetUserId);
            log.info("用户解封成功: operatorId={} targetId={}", operatorUserId, targetUserId);
            return true;
        } else {
            log.warn("用户解封失败（数据库未更新）: operatorId={} targetId={}", operatorUserId, targetUserId);
            return false;
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public boolean promoteToAdmin(Long targetUserId, Long operatorUserId) {
        if (operatorUserId == null) {
            throw new RuntimeException("未获取到操作者ID，无法执行提升");
        }
        Users operator = usersMapper.selectById(operatorUserId);
        if (operator == null) {
            throw new RuntimeException("操作者不存在");
        }
        Integer operatorRole = operator.getRole();
        // 严格只允许二级管理员（role == 2）操作
        if (!Objects.equals(operatorRole, 2)) {
            throw new RuntimeException("权限不足，只有二级管理员可以提升用户为一级管理员");
        }

        Users target = usersMapper.selectById(targetUserId);
        if (target == null) {
            throw new RuntimeException("目标用户不存在");
        }
        Integer targetRole = target.getRole();
        if (!Objects.equals(targetRole, 0)) {
            throw new RuntimeException("只能提升 role 为 0 的普通用户为一级管理员");
        }

        target.setRole(1);
        int rows = usersMapper.updateById(target);
        if (rows > 0) {
            redisUtils.delete("user:profile:" + targetUserId);
            log.info("提升为一级管理员成功: operatorId={} targetId={}", operatorUserId, targetUserId);
            return true;
        } else {
            log.warn("提升为一级管理员失败（数据库未更新）: operatorId={} targetId={}", operatorUserId, targetUserId);
            return false;
        }
    }

    @Override
    @org.springframework.transaction.annotation.Transactional
    public boolean demoteAdmin(Long targetUserId, Long operatorUserId) {
        if (operatorUserId == null) {
            throw new RuntimeException("未获取到操作者ID，无法执行取消");
        }
        Users operator = usersMapper.selectById(operatorUserId);
        if (operator == null) {
            throw new RuntimeException("操作者不存在");
        }
        Integer operatorRole = operator.getRole();
        // 严格只允许二级管理员（role == 2）操作
        if (!Objects.equals(operatorRole, 2)) {
            throw new RuntimeException("权限不足，只有二级管理员可以取消一级管理员");
        }

        Users target = usersMapper.selectById(targetUserId);
        if (target == null) {
            throw new RuntimeException("目标用户不存在");
        }
        Integer targetRole = target.getRole();
        if (!Objects.equals(targetRole, 1)) {
            throw new RuntimeException("只能取消 role 为 1 的一级管理员");
        }

        target.setRole(0);
        int rows = usersMapper.updateById(target);
        if (rows > 0) {
            redisUtils.delete("user:profile:" + targetUserId);
            log.info("取消一级管理员成功: operatorId={} targetId={}", operatorUserId, targetUserId);
            return true;
        } else {
            log.warn("取消一级管理员失败（数据库未更新）: operatorId={} targetId={}", operatorUserId, targetUserId);
            return false;
        }
    }
}
