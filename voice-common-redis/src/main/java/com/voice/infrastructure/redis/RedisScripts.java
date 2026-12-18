package com.voice.infrastructure.redis;

import org.redisson.api.RScript;
import org.redisson.api.RedissonClient;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.io.ClassPathResource;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;

/**
 * 统一 Lua 的返回类型和键参数，业务模块负责脚本内容及错误语义。
 *
 * @author scx
 */
public final class RedisScripts {
    /** 记录客户端收到结果的耗时，不采集请求参数或原始返回值。 */
    private static final Logger LOG = LoggerFactory.getLogger(RedisScripts.class);
    /** 只有从类路径装载的脚本有名称，调用时不登记动态内容。 */
    private static final Map<String, String> NAMES = new ConcurrentHashMap<>();
    /** 慢调用告警阈值，按服务进程的 JVM 参数设置。 */
    private static final long SLOW_MICROS = TimeUnit.MILLISECONDS.toMicros(
            Math.max(1L, Long.getLong("voice.redis.slow-script-ms", 20L)));
    /** 入口脚本只允许直接引用同模块的共享片段。 */
    private static final String INCLUDE = "-- @include ";

    /** 在类初始化时加载独立入口，展开一层公共片段，仍只向 Redis 提交一次执行。 */
    public static String load(String path) {
        ClassPathResource entry = new ClassPathResource("lua/" + path);
        try {
            StringBuilder script = new StringBuilder();
            for (String line : entry.getContentAsString(StandardCharsets.UTF_8).lines().toList()) {
                String content = line;
                if (line.startsWith(INCLUDE)) {
                    String fragment = line.substring(INCLUDE.length()).trim();
                    // 限制片段来源，避免误引另一个业务入口或形成循环依赖。
                    if (!fragment.matches("shared/[a-z0-9-]+[.]lua")) {
                        throw new IllegalStateException("无效的 Lua 片段路径 " + fragment);
                    }
                    content = entry.createRelative(fragment).getContentAsString(StandardCharsets.UTF_8);
                    if (content.contains(INCLUDE)) {
                        throw new IllegalStateException("Lua 片段不能嵌套引用 " + fragment);
                    }
                }
                script.append(content).append('\n');
            }
            String source = script.toString();
            NAMES.put(source, path);
            return source;
        } catch (IOException ex) {
            throw new IllegalStateException("Redis 脚本加载失败 " + path, ex);
        }
    }

    private RedisScripts() {
    }

    /** 保留空串与空结果的区别，供登录和房间协议分别判定。 */
    public static String text(RedissonClient redis, String script, List<String> keys, String... args) {
        return execute(redis, script, RScript.ReturnType.VALUE, keys, args);
    }

    /** 数量和任务认领脚本直接读取 Redis 整数，避免字符串反序列化。 */
    public static Long number(RedissonClient redis, String script, List<String> keys, String... args) {
        return execute(redis, script, RScript.ReturnType.INTEGER, keys, args);
    }

    /** 统计一次完整的脚本调用，耗时包含网络及 Redis 排队时间。 */
    private static <T> T execute(RedissonClient redis, String script, RScript.ReturnType type,
                                 List<String> keys, String... args) {
        long start = System.nanoTime();
        boolean completed = false;
        try {
            T result = redis.getScript().eval(RScript.Mode.READ_WRITE, script, type,
                    new ArrayList<>(keys), (Object[]) args);
            completed = true;
            return result;
        } finally {
            // 慢请求和执行异常始终告警，普通请求仅在调试时记录，业务拒绝属于正常响应。
            long micros = TimeUnit.NANOSECONDS.toMicros(System.nanoTime() - start);
            boolean warn = !completed || micros >= SLOW_MICROS;
            if (warn || LOG.isDebugEnabled()) {
                (warn ? LOG.atWarn() : LOG.atDebug()).log("redis.lua script={} elapsedUs={} completed={}",
                        NAMES.getOrDefault(script, "unknown"), micros, completed);
            }
        }
    }
}
