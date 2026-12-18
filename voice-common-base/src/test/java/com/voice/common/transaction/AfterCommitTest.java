package com.voice.common.transaction;

import org.junit.jupiter.api.Test;
import org.springframework.transaction.support.TransactionSynchronization;
import org.springframework.transaction.support.TransactionSynchronizationManager;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/**
 * 验证事务提交、回滚及可恢复任务的异常隔离。
 *
 * @author scx
 */
class AfterCommitTest {
    /** 无事务立即执行。没有补偿约定的异常仍交由调用方处理。 */
    @Test
    void immediateFailureUsesSelectedPolicy() {
        var failures = new ArrayList<RuntimeException>();
        var failure = new IllegalStateException();
        Runnable task = () -> { throw failure; };
        assertThrows(IllegalStateException.class, () -> AfterCommit.run(task));
        AfterCommit.recoverable(task, failures::add);
        assertEquals(List.of(failure), failures);
    }

    /** 模拟提交，第一条任务失败不能阻止第二条执行。 */
    @Test
    void defersAndIsolatesCommittedTasks() {
        var events = new ArrayList<String>();
        TransactionSynchronizationManager.initSynchronization();
        try {
            AfterCommit.recoverable(() -> { throw new IllegalStateException(); }, ex -> events.add("retry"));
            AfterCommit.run(() -> events.add("next"));
            assertEquals(List.of(), events);
            TransactionSynchronizationManager.getSynchronizations().forEach(TransactionSynchronization::afterCommit);
            assertEquals(List.of("retry", "next"), events);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }

    /** 回滚不应提交任务或触发失败补偿。 */
    @Test
    void skipsRolledBackTasks() {
        var events = new ArrayList<String>();
        TransactionSynchronizationManager.initSynchronization();
        try {
            AfterCommit.recoverable(() -> events.add("run"), ex -> events.add("retry"));
            TransactionSynchronizationManager.getSynchronizations().forEach(
                    sync -> sync.afterCompletion(TransactionSynchronization.STATUS_ROLLED_BACK));
            assertEquals(List.of(), events);
        } finally {
            TransactionSynchronizationManager.clearSynchronization();
        }
    }
}
