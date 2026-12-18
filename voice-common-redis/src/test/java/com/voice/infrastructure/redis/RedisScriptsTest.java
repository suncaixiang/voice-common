package com.voice.infrastructure.redis;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.Test;
import org.redisson.api.RedissonClient;
import org.slf4j.LoggerFactory;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

/**
 * 验证脚本入口与公共片段的加载边界。
 *
 * @author scx
 */
class RedisScriptsTest {
    /** 按声明顺序展开同目录的公共逻辑。 */
    @Test
    void expandsSharedFragment() {
        assertEquals("""
                -- 加载顺序用例。先展开共享片段，再返回片段中定义的局部变量。

                -- 为 read.lua 提供局部变量，验证展开后入口能直接读取它。

                local n = 1
                return n
                """, RedisScripts.load("test/read.lua"));
    }

    /** 异常必须向上传递，耗时日志只允许出现脚本路径和统计字段。 */
    @Test
    void timesFailuresWithoutLoggingArguments() {
        var redis = mock(RedissonClient.class);
        when(redis.getScript()).thenThrow(new IllegalStateException("private-detail"));
        Logger logger = (Logger) LoggerFactory.getLogger(RedisScripts.class);
        var events = new ListAppender<ILoggingEvent>();
        events.start();
        logger.addAppender(events);
        try {
            String script = RedisScripts.load("test/read.lua");
            assertThrows(IllegalStateException.class,
                    () -> RedisScripts.text(redis, script, List.of("private-key"), "private-arg"));
            String message = events.list.getFirst().getFormattedMessage();
            assertTrue(message.contains("script=test/read.lua"));
            assertTrue(message.contains("elapsedUs="));
            assertTrue(message.contains("completed=false"));
            assertFalse(message.contains("private"));
        } finally {
            logger.detachAppender(events);
            events.stop();
        }
    }

    /** 入口缺失或试图加载其他业务入口时立即报错。 */
    @Test
    void rejectsInvalidEntry() {
        assertThrows(IllegalStateException.class, () -> RedisScripts.load("test/missing.lua"));
        assertThrows(IllegalStateException.class, () -> RedisScripts.load("test/invalid.lua"));
    }
}
