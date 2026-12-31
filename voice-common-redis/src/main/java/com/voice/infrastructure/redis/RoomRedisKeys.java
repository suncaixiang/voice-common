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

    /** 房间拉黑及房主个人拉黑共用的准入集合。 */
    public static String blacklist(String room) {
        return BASE + room + ":blacklist";
    }

    /** 个人方向仅根据房主判断，和房间名单的裸用户号分开。 */
    public static String ownerBlock(String user) {
        return "owner:" + user;
    }

    /** 用户当前房间索引。 */
    public static String user(String userId) {
        return BASE + "user:" + userId;
    }

    /** 房主用户号，成员角色判断使用。 */
    public static String owner(String roomNo) {
        return BASE + roomNo + ":owner";
    }

    /** 房间准入方式，仅在公开房和密码房之间切换时失效。 */
    public static String access(String roomNo) {
        return BASE + roomNo + ":access";
    }

    /** 房间解散标记，独立于房主和准入方式的缓存。 */
    public static String closed(String roomNo) {
        return BASE + roomNo + ":closed";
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
