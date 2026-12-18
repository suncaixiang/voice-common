package com.voice.common.transaction;

import java.util.function.Consumer;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

/**
 * 将依赖已提交数据的操作推迟到事务提交后，回滚时自动跳过。
 *
 * @author scx
 */
public final class AfterCommit {
    private AfterCommit() {
    }

    /** 后置操作失败时由调用方记录可重试的业务标识，不能让单个任务中断后续回调。 */
    public static void recoverable(Runnable task, Consumer<RuntimeException> onFailure) {
        // 只适用于已有持久化待办的业务。回调失败后，原待办由业务调度器重新领取。
        run(() -> {
            try {
                task.run();
            } catch (RuntimeException ex) {
                onFailure.accept(ex);
            }
        });
    }

    /** 无事务立即执行。回调如需写库，应通过独立事务提交。 */
    public static void run(Runnable task) {
        if (!TransactionSynchronizationManager.isSynchronizationActive()) {
            task.run();
            return;
        }
        // 由调用方决定失败时重试或上报，避免统一吞掉异常。
        TransactionSynchronizationManager.registerSynchronization(new TransactionSynchronization() {
            @Override
            public void afterCommit() {
                task.run();
            }
        });
    }
}
