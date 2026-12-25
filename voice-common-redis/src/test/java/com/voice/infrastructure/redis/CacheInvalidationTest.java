package com.voice.infrastructure.redis;

import org.junit.jupiter.api.Test;
import org.redisson.api.RAtomicLong;
import org.redisson.api.RKeys;
import org.redisson.api.RedissonClient;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.timeout;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

/**
 * 缓存切换后才通知读取方，事务回滚不通知。
 *
 * @author scx
 */
class CacheInvalidationTest {
    /** 只有提交回调允许推进版本，首次失败后仍须在重试成功时通知。 */
    @Test
    void notifiesAfterSuccessfulRetryOnly() {
        var cache = new RedisObjectCache();
        var client = mock(RedissonClient.class);
        var version = mock(RAtomicLong.class);
        var notify = mock(Runnable.class);
        when(client.getAtomicLong("k:version")).thenReturn(version);
        when(client.getKeys()).thenReturn(mock(RKeys.class));
        when(version.getAndIncrement()).thenThrow(new IllegalStateException()).thenReturn(1L);
        ReflectionTestUtils.setField(cache, "redis", client);
        TransactionSynchronizationManager.initSynchronization();
        try {
            cache.clear("k", notify);
            verifyNoInteractions(version, notify);
            TransactionSynchronizationManager.getSynchronizations().forEach(sync -> sync.afterCommit());
            verify(notify, timeout(5000)).run();
            var ordered = inOrder(version, notify);
            ordered.verify(version, times(2)).getAndIncrement();
            ordered.verify(notify).run();
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
            cache.shutdown();
        }
    }

    /** 缓存最后一次重试成功后通知仍可独立重试，不重复推进版本。 */
    @Test
    void retriesOnlyNotification() {
        var invalidation = new CacheInvalidation();
        var client = mock(RedissonClient.class);
        var version = mock(RAtomicLong.class);
        var notify = mock(Runnable.class);
        when(client.getAtomicLong("k:version")).thenReturn(version);
        when(client.getKeys()).thenReturn(mock(RKeys.class));
        org.mockito.Mockito.doThrow(new IllegalStateException()).doNothing().when(notify).run();
        try {
            invalidation.advance(client, "k", 3, notify);
            verify(notify, timeout(5000).times(2)).run();
            verify(version).getAndIncrement();
        } finally {
            invalidation.shutdown();
        }
    }
}
