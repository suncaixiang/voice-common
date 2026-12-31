package com.voice.common.error;

import org.springframework.http.HttpStatus;

/**
 * 业务错误码。接口失败时由全局异常转成响应。
 *
 * @author scx
 */
public enum ErrorCode {
    /** 请求参数不正确。 */
    BAD_REQUEST(40000, HttpStatus.BAD_REQUEST, "请求参数不正确"),
    /** 未登录或登录已失效。 */
    UNAUTHORIZED(40100, HttpStatus.UNAUTHORIZED, "未登录或登录已失效"),
    /** 没有权限执行该操作。 */
    FORBIDDEN(40300, HttpStatus.FORBIDDEN, "没有权限执行该操作"),
    /** 资源不存在。 */
    NOT_FOUND(40400, HttpStatus.NOT_FOUND, "资源不存在"),
    /** 资源状态冲突。 */
    CONFLICT(40900, HttpStatus.CONFLICT, "资源状态冲突"),
    /** 服务器内部错误。 */
    INTERNAL(50000, HttpStatus.INTERNAL_SERVER_ERROR, "服务器内部错误"),
    /** 授权失败。 */
    AUTH_FAILED(40101, HttpStatus.UNAUTHORIZED, "授权失败"),
    /** 未携带登录凭证。 */
    TOKEN_MISSING(40102, HttpStatus.UNAUTHORIZED, "未携带登录凭证"),
    /** 访问凭证无效或已过期。 */
    ACCESS_TOKEN_INVALID_OR_EXPIRED(40103, HttpStatus.UNAUTHORIZED, "访问凭证无效或已过期"),
    /** 刷新凭证无效或已过期。 */
    REFRESH_TOKEN_INVALID_OR_EXPIRED(40104, HttpStatus.UNAUTHORIZED, "刷新凭证无效或已过期"),
    /** 登录已注销。 */
    SESSION_REVOKED(40105, HttpStatus.UNAUTHORIZED, "登录已注销"),
    /** 刷新凭证已使用。 */
    REFRESH_TOKEN_REUSED(40106, HttpStatus.UNAUTHORIZED, "刷新凭证已使用"),
    /** 刷新请求已经被后续轮换取代，客户端应保留新凭证。 */
    REFRESH_SUPERSEDED(40906, HttpStatus.CONFLICT, "刷新结果已被更新"),
    /** 同一平台需要先解绑原身份，禁止静默覆盖。 */
    IDENTITY_ALREADY_BOUND(40907, HttpStatus.CONFLICT, "当前平台已绑定其他第三方账号，请先解绑"),
    /** 第三方身份已被占用，不透露账号归属。 */
    IDENTITY_IN_USE(40908, HttpStatus.CONFLICT, "该第三方账号已绑定其他账号"),
    /** 正式账号至少保留一个可登录的身份。 */
    IDENTITY_LAST_REQUIRED(40909, HttpStatus.CONFLICT, "至少保留一个登录方式"),
    /** 账号已封禁。 */
    BANNED(40301, HttpStatus.FORBIDDEN, "账号已封禁"),
    /** 当前设备已达到注册上限。 */
    DEVICE_LIMIT(40302, HttpStatus.FORBIDDEN, "当前设备已达到注册上限"),
    /** 当前 IP 已达到注册上限。 */
    IP_LIMIT(40303, HttpStatus.FORBIDDEN, "当前IP已达到注册上限"),
    /** 未满 18 岁。 */
    UNDERAGE(40304, HttpStatus.FORBIDDEN, "未满18岁"),
    /** 不能关注自己。 */
    CANNOT_FOLLOW_SELF(40305, HttpStatus.FORBIDDEN, "不能关注自己"),
    /** 对方已封禁或资料未完成，不能新关注或私聊。 */
    TARGET_USER_UNAVAILABLE(40306, HttpStatus.FORBIDDEN, "对方账号不可用"),
    /** 关注人数已达上限。 */
    FOLLOWING_LIMIT_REACHED(40307, HttpStatus.FORBIDDEN, "关注人数已达上限"),
    /** 自己的好友人数已达上限。 */
    FRIEND_LIMIT_REACHED(40308, HttpStatus.FORBIDDEN, "好友人数已达上限"),
    /** 对方的好友人数已达上限。 */
    TARGET_FRIEND_LIMIT_REACHED(40309, HttpStatus.FORBIDDEN, "对方好友人数已达上限"),
    /** 资料未完成，不能关注或私聊。 */
    PROFILE_INCOMPLETE(40310, HttpStatus.FORBIDDEN, "资料未完成，不能关注"),
    /** 操作繁忙，请稍后重试。 */
    BUSY(40901, HttpStatus.CONFLICT, "操作繁忙，请稍后重试"),
    /** 已经创建过房间。解散后客户端也不能再创建。 */
    ROOM_EXISTS(40903, HttpStatus.CONFLICT, "已经创建过房间"),
    /** 尚未确认进房。 */
    ROOM_NOT_JOINED(40311, HttpStatus.FORBIDDEN, "尚未确认进房"),
    /** 房间会话已失效。 */
    ROOM_SESSION_EXPIRED(40312, HttpStatus.FORBIDDEN, "房间会话已失效"),
    /** 房间与当前会话不匹配。 */
    ROOM_SESSION_MISMATCH(40313, HttpStatus.FORBIDDEN, "房间与当前会话不匹配"),
    /** 房间操作权限不足。 */
    ROOM_PERMISSION_DENIED(40314, HttpStatus.FORBIDDEN, "房间操作权限不足"),
    /** 当前用户在该房间的黑名单中。 */
    ROOM_BLACKLISTED(40315, HttpStatus.FORBIDDEN, "你已被该房间拉黑，无法进入房间"),
    /** 当前操作需要正式账号，游客仍保持登录。 */
    GUEST_RESTRICTED(40316, HttpStatus.FORBIDDEN, "该功能仅限正式账号使用"),
    /** 任一方向个人拉黑后禁止直接互动。 */
    INTERACTION_RESTRICTED(40317, HttpStatus.FORBIDDEN, "当前无法与该用户互动"),
    /** 受保护房间需要输入密码。 */
    ROOM_PASSWORD_REQUIRED(40320, HttpStatus.FORBIDDEN, "请输入房间密码"),
    /** 可继续尝试的密码错误。 */
    ROOM_PASSWORD_INCORRECT(40321, HttpStatus.FORBIDDEN, "房间密码错误，请重新输入"),
    /** 同一用户在本房间的尝试次数已用尽。 */
    ROOM_PASSWORD_LOCKED(40322, HttpStatus.FORBIDDEN, "密码错误次数过多，请稍后再试"),
    /** 被踢出后暂时不能进入原房间。 */
    ROOM_KICKED(40323, HttpStatus.FORBIDDEN, "你已被踢出该房间，请稍后再试"),
    /** 房间管理员已满。 */
    ROOM_ADMIN_LIMIT(40904, HttpStatus.CONFLICT, "房间管理员已满"),
    /** 请求过于频繁。 */
    TOO_MANY_REQUESTS(42900, HttpStatus.TOO_MANY_REQUESTS, "请求过于频繁"),
    /** 登录服务暂时不可用。 */
    AUTH_SERVICE_UNAVAILABLE(50300, HttpStatus.SERVICE_UNAVAILABLE, "登录服务暂时不可用"),
    /** 在线状态暂时不可用。 */
    PRESENCE_UNAVAILABLE(50301, HttpStatus.SERVICE_UNAVAILABLE, "在线状态暂时不可用"),
    /** 分页期间房间名单已变化。 */
    ROOM_LIST_CHANGED(40905, HttpStatus.CONFLICT, "房间名单已变化，请刷新"),
    /** 通用依赖不可用。 */
    DEPENDENCY_UNAVAILABLE(50303, HttpStatus.SERVICE_UNAVAILABLE, "依赖服务暂时不可用"),
    /** 房间状态存储不可用。 */
    ROOM_UNAVAILABLE(50304, HttpStatus.SERVICE_UNAVAILABLE, "房间服务暂时不可用"),
    /** 即时通讯暂时不可用。 */
    IM_UNAVAILABLE(50302, HttpStatus.SERVICE_UNAVAILABLE, "即时通讯暂时不可用");

    /** 业务码。成功响应不使用这里的值。 */
    private final int code;
    /** 对应的 HTTP 状态。 */
    private final HttpStatus httpStatus;
    /** 默认提示。调用方可以另给说明。 */
    private final String message;

    ErrorCode(int code, HttpStatus httpStatus, String message) {
        this.code = code;
        this.httpStatus = httpStatus;
        this.message = message;
    }

    public int code() {
        return code;
    }

    public HttpStatus httpStatus() {
        return httpStatus;
    }

    public String message() {
        return message;
    }
}
