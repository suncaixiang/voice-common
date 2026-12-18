package com.voice.infrastructure.redis;

/**
 * 房间服务和长连接共享的 Redis 键及广播频道。
 *
 * @author scx
 */
public final class RoomRedisKeys {
    /** 使用同一哈希槽，允许原子切房。 */
    public static final String BASE = "{rooms}:";
    /** 房间在线截止时间。 */
    public static final String HEARTBEAT = BASE + "heartbeat";

    private RoomRedisKeys() {
    }

    /** 用户当前房间索引。 */
    public static String user(String userId) {
        return BASE + "user:" + userId;
    }

    /** 房间基本信息。 */
    public static String info(String roomNo) {
        return BASE + roomNo + ":info";
    }

    /** 管理员集合。 */
    public static String admins(String roomNo) {
        return BASE + roomNo + ":admins";
    }

    /** 房间成员快照。 */
    public static String members(String roomNo) {
        return BASE + roomNo + ":members";
    }

    /** 复用环境前缀，和单人推送分开。 */
    public static String channel(String pushChannel) {
        return pushChannel + ":room";
    }
}
