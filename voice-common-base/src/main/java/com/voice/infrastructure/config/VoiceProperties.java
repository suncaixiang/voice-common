package com.voice.infrastructure.config;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.List;

/**
 * voice 前缀下的运行配置。
 *
 * @author scx
 */
@Data
@Component
@ConfigurationProperties(prefix = "voice")
public class VoiceProperties {
    private Docs docs = new Docs();
    private Auth auth = new Auth();
    private Security security = new Security();
    private Geo geo = new Geo();
    private Presence presence = new Presence();
    private Cache cache = new Cache();

    /**
     * 接口文档是否开放。
     *
     * @author scx
     */
    @Data
    public static class Docs {
        private boolean enabled = false;
    }

    /**
     * 登录校验配置，含各平台身份。
     *
     * @author scx
     */
    @Data
    public static class Auth {
        private String jwtSecret = "";
        private boolean allowDevAdapter = false;
        private String devSecret = "";
        private Google google = new Google();
        private Apple apple = new Apple();
        private Facebook facebook = new Facebook();
    }

    /**
     * Google 登录允许的客户端 ID。
     *
     * @author scx
     */
    @Data
    public static class Google {
        private String clientIds = "";
    }

    /**
     * Apple 登录允许的客户端 ID。
     *
     * @author scx
     */
    @Data
    public static class Apple {
        private String clientIds = "";
    }

    /**
     * Facebook 应用编号和密钥。
     *
     * @author scx
     */
    @Data
    public static class Facebook {
        private String appId = "";
        private String appSecret = "";
    }

    /**
     * 转发地址信任和令牌安全配置。
     *
     * @author scx
     */
    @Data
    public static class Security {
        private boolean trustForwarded = false;
        private Token token = new Token();
    }

    /**
     * Access Token、Refresh Token 和登录会话的有效期。时间全部来自配置。
     *
     * @author scx
     */
    @Data
    public static class Token {
        private Duration accessTokenTtl = Duration.ofMinutes(30);
        private Duration refreshTokenTtl = Duration.ofDays(30);
        private Duration sessionTtl = Duration.ofDays(30);
        private Duration accessTokenGracePeriod = Duration.ofSeconds(120);
        /** 有效业务请求更新活跃时间和会话期限的最小间隔。 */
        private Duration renewalInterval = Duration.ofMinutes(5);
        private boolean refreshReplayDetection = true;
        private String redisKeyPrefix = "auth:app:";
        private String adminRedisKeyPrefix = "auth:admin:";
        private Duration refreshUsedTtl = Duration.ofHours(24);
        private Duration refreshIdempotencyTtl = Duration.ofSeconds(60);
        private int refreshRateLimit = 30;
        private Duration refreshRateWindow = Duration.ofMinutes(1);
        private List<String> renewalSkipPaths = new ArrayList<>();
    }

    /**
     * 按 IP 解析国家。
     *
     * @author scx
     */
    @Data
    public static class Geo {

        /** MaxMind GeoLite2-Country 的 mmdb 路径。没配时国家留空，不挡住登录。 */
        private String countryDb = "";
        /** MaxMind 账号编号。没配时不下载国家库。 */
        private String accountId = "";
        /** MaxMind License Key。没配时不下载。日志里不打印。 */
        private String licenseKey = "";
    }

    /**
     * 用户实时在线。心跳和连接有效期全部来自配置。
     *
     * @author scx
     */
    @Data
    public static class Presence {
        /** 客户端心跳间隔。协议 hello 告诉客户端。 */
        private Duration heartbeatInterval = Duration.ofSeconds(30);
        /** 单条连接在 Redis 里的有效期。超时视为离线。 */
        private Duration connectionTtl = Duration.ofSeconds(90);
        /** WebSocket 实例清理过期连接的间隔。 */
        private Duration cleanupInterval = Duration.ofSeconds(30);
        /** 单次原子清理的候选上限，避免大批过期时阻塞其他请求。 */
        private int cleanupBatchSize = 500;
        /** 每轮允许的最大批次数。 */
        private int cleanupMaxBatches = 20;
        /** 每轮清理的时间预算，毫秒。 */
        private long cleanupBudgetMs = 100;
        /** 踢人频道的逻辑名。实际 Redis 频道带 {presence} hash tag。 */
        private String kickChannel = "presence:kick";
        /** 后台筛选在线主键时单次上限。 */
        private int onlineScanLimit = 10000;
        /** 在线状态 Redis 键前缀。带 hash tag，预留 Cluster。 */
        private String redisKeyPrefix = "{presence}:";
    }

    /**
     * 配置缓存。国家、Banner、用户设置和屏蔽词共用这一份有效期。
     *
     * @author scx
     */
    @Data
    public static class Cache {
        /** 没配、零或负数时按这个有效期写 Redis，避免永久键。 */
        private static final Duration DEFAULT_TTL = Duration.ofMinutes(10);
        /** 配置缓存键的有效期。没配、零或负数时按 10 分钟。 */
        private Duration ttl = DEFAULT_TTL;

        /**
         * 写入 Redis 用的有效期。没配或非法时按 10 分钟。
         */
        public Duration getTtl() {
            // 0 或负数会在 Redis 里变成不过期键，按 10 分钟写。
            if (ttl == null || ttl.isZero() || ttl.isNegative()) {
                return DEFAULT_TTL;
            }
            return ttl;
        }
    }
}
