package com.voice.infrastructure.redis;

import org.redisson.api.RedissonClient;

import java.util.function.BooleanSupplier;
import java.util.function.Function;
import java.util.function.Supplier;

/**
 * 按业务键尝试互斥执行。锁由看门狗续期，争用时立即执行调用方指定的分支。
 *
 * @author scx
 */
public final class DistributedLockExecutor {
    private DistributedLockExecutor() {
    }

    /** 普通互斥操作，未获取锁时不执行写操作。 */
    public static <T> T tryExecute(RedissonClient redis, String key, Supplier<T> task, Supplier<T> busy) {
        return tryExecute(redis, key, ignored -> task.get(), busy);
    }

    /** 长批次可在推进进度前检查当前线程是否仍持锁。 */
    public static <T> T tryExecute(RedissonClient redis, String key, Function<BooleanSupplier, T> task, Supplier<T> busy) {
        var lock = redis.getLock(key);
        if (!lock.tryLock()) {
            return busy.get();
        }
        try {
            return task.apply(lock::isHeldByCurrentThread);
        } finally {
            // 看门狗续期失败后锁可能已被其他实例持有，禁止释放新持有者的锁。
            if (lock.isHeldByCurrentThread()) {
                lock.unlock();
            }
        }
    }
}
