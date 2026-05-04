# Redis 集成指南

## 1. Redis 在项目中的作用

Redis 在本项目中承担两项核心职责：

- **Token 会话管理**：登录成功后将 JWT Token 存入 Redis，拦截器通过 Redis 验证 Token 有效性，支持主动注销和强制下线。
- **数据缓存**：缓存用户信息、帖子列表等高频查询数据，降低 MySQL 负载，提升接口响应速度。

## 2. 环境准备

### 2.1 安装 Redis

| 平台 | 安装方式 |
|------|---------|
| macOS | `brew install redis && brew services start redis` |
| Linux | `sudo apt-get install redis-server` |
| Docker | `docker run -d --name redis -p 6379:6379 redis` |

### 2.2 添加 Maven 依赖

在 `pom.xml` 中添加：

```xml
<dependency>
    <groupId>org.springframework.boot</groupId>
    <artifactId>spring-boot-starter-data-redis</artifactId>
</dependency>
<dependency>
    <groupId>org.apache.commons</groupId>
    <artifactId>commons-pool2</artifactId>
</dependency>
```

### 2.3 配置连接信息

在 `application.yml` 中配置：

```yaml
spring:
  redis:
    host: ${REDIS_HOST:127.0.0.1}
    port: ${REDIS_PORT:6379}
    # password: ${REDIS_PASSWORD:}
    database: 0
    timeout: 5000ms
    lettuce:
      pool:
        max-active: 8
        max-idle: 8
        min-idle: 0
        max-wait: -1ms
```

## 3. 配置序列化

默认的 `RedisTemplate` 使用 Java 序列化，存储为二进制数据，不便于调试。项目中已配置 `RedisConfig.java` 将 Key 序列化为字符串，Value 序列化为 JSON。

**文件位置**：`modular/prosperity/constant/config/RedisConfig.java`

```java
@Configuration
public class RedisConfig {

    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);

        StringRedisSerializer stringSerializer = new StringRedisSerializer();
        template.setKeySerializer(stringSerializer);
        template.setHashKeySerializer(stringSerializer);

        GenericJackson2JsonRedisSerializer jsonSerializer =
                new GenericJackson2JsonRedisSerializer(objectMapper());
        template.setValueSerializer(jsonSerializer);
        template.setHashValueSerializer(jsonSerializer);

        template.afterPropertiesSet();
        return template;
    }

    private ObjectMapper objectMapper() {
        ObjectMapper mapper = new ObjectMapper();
        mapper.registerModule(new JavaTimeModule());
        mapper.setVisibility(PropertyAccessor.ALL, JsonAutoDetect.Visibility.ANY);
        BasicPolymorphicTypeValidator ptv = BasicPolymorphicTypeValidator.builder()
                .allowIfBaseType(Object.class)
                .build();
        mapper.activateDefaultTyping(ptv,
                ObjectMapper.DefaultTyping.NON_FINAL, JsonTypeInfo.As.PROPERTY);
        return mapper;
    }
}
```

## 4. RedisUtils 工具类

项目封装了 `RedisUtils` 工具类，提供简洁的 Redis 操作接口。

**文件位置**：`modular/prosperity/constant/utils/RedisUtils.java`

### 4.1 方法列表

| 方法 | 说明 |
|------|------|
| `set(key, value, timeout, unit)` | 设置键值对并指定过期时间 |
| `get(key)` | 获取值 |
| `delete(key)` | 删除键 |
| `hasKey(key)` | 判断键是否存在 |
| `expire(key, timeout, unit)` | 设置过期时间 |
| `getExpire(key)` | 获取剩余过期时间（秒） |
| `getExpire(key, unit)` | 获取剩余过期时间（指定单位） |
| `incr(key, delta)` | 递增 |
| `decr(key, delta)` | 递减 |

### 4.2 使用示例

```java
@Service
public class SomeServiceImpl {

    @Autowired
    private RedisUtils redisUtils;

    // 缓存用户信息，30分钟过期
    public void cacheUser(Long userId, User user) {
        redisUtils.set("user:info:" + userId, user, 30, TimeUnit.MINUTES);
    }

    // 读取缓存
    public User getCachedUser(Long userId) {
        return (User) redisUtils.get("user:info:" + userId);
    }

    // 删除缓存
    public void evictUser(Long userId) {
        redisUtils.delete("user:info:" + userId);
    }

    // Token 管理
    public void saveToken(Long userId, String token) {
        redisUtils.set("login:token:" + userId, token, 24, TimeUnit.HOURS);
    }

    public void removeToken(Long userId) {
        redisUtils.delete("login:token:" + userId);
    }
}
```

## 5. Key 命名规范

项目中 Redis Key 采用冒号分隔的层级命名：

| 用途 | Key 格式 | 示例 |
|------|---------|------|
| 用户信息缓存 | `user:info:{userId}` | `user:info:1` |
| 登录 Token | `login:token:{userId}` | `login:token:1` |
| Token 黑名单 | `token:blacklist:{token}` | `token:blacklist:eyJ...` |
