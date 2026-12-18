# 后端仓库

五个仓库独立构建。当前交付范围、数据库升级及前端联调入口见[2026-12-16 变更总览](changes-2026-12-16.md)。

```text
voice-common        公共技术组件，普通 JAR
voice-core          公共业务，普通 JAR
voice-app           客户端。base 请求响应，service 编排，web 启动，8080，/app
voice-admin         运营后台。同样三层，web 启动，8081，/admin
voice-websocket     长连接。8082，/ws
```

不使用 Spring Cloud、Nacos、Gateway、Feign、Dubbo。认证继续用现有 Access Token 和 Refresh Token，不引入 Spring Security。

## 依赖

```text
voice-app-web → voice-app-service → voice-app-base
voice-admin-web → voice-admin-service → voice-admin-base
voice-app-service → voice-core-user → voice-core-config → voice-common
voice-app-service → voice-core-room → voice-core-user
voice-app-service → voice-core-infrastructure → voice-common
voice-admin-web → voice-core-config
voice-admin-web → voice-core-infrastructure
voice-admin-service → voice-core-room → voice-core-user
voice-websocket → voice-core-user → voice-common
```

- Common 不依赖 Core，也不依赖任何一个接口服务。
- Core 不依赖 APP 或 Admin。
- APP 不依赖 Admin。Admin 不依赖 APP。
- Maven Enforcer 会拒绝上述反向依赖。
- 本地还没有 GitLab Maven 仓库时，先 `mvn install` Common，再安装 Core，然后构建 APP、Admin 和 WebSocket。

groupId 继续用现有的 `com.voice`。Java 包继续用 `com.voice`，不改成 `com.aeryn.voice`，避免把已经写好的类全部改名。

本地版本是 `1.0.0-SNAPSHOT`。正式发布必须使用不可覆盖的固定版本，不能用 SNAPSHOT。

## Common

只放已有技术代码。没有业务的模块不建。

| 模块 | 现有内容 |
|---|---|
| voice-common-bom | 内部模块和第三方依赖版本 |
| voice-common-base | 统一响应、错误码、分页、时钟、配置绑定和事务提交回调 |
| voice-common-web | 全局异常、请求号、UTF-8、文档开关、客户端 IP |
| voice-common-redis | Redisson 连接、版本化对象缓存、Lua 执行、分布式锁、批次扫描和房间共享键 |
| voice-common-security | Bearer 解析、Token 随机数、格式校验、SHA-256 |

没有单独的日志、国际化和 MyBatis 模块。日志仍用 SLF4J。MyBatis 配置留在各服务的 `voice-defaults.yml`。

`VoiceProperties` 留在 Common。文档开关、转发头和 Token 参数同时被 Web 组件和 Core 读取。拆开会让 Common 去依赖 Core。

## Core

| 模块 | 现有内容 |
|---|---|
| voice-core-config | 基础配置。屏蔽词、用户设置、国家配置和对应缓存 |
| voice-core-user | 账号、登录、会话、刷新、注销、资料、昵称、实时在线、关注、红点、出站帧。头像和背景图存对象键。上传记录和审核记录也在这里 |
| voice-core-room | 语音房资料、关注、成员会话、管理员、RTC 听众凭证和解散清理。不依赖 App、Admin |
| voice-core-infrastructure | 第三方基础设施。阿里云图片审核、AWS S3 按场景上传图片。上传接口不审核。头像和背景图在完善资料提交时才审核 |

没有钱包、礼物、公会等代码。房间模块已经建立，不要再平行写一套。

Mapper 继续直接给 Service 使用，不为了分层再包一层空的 Repository。数据库实体仍叫 `dataobject`，不改名。Core 不返回 `ApiResponse`，也不接收 APP 的 Request。

登录入参在 Core 里是 `LoginCommand`。完善资料入参是 `CompleteProfileCommand`。刷新结果是 `RefreshResult`，不含固定的 `Bearer`。

Google、Apple、Facebook 的身份校验和登录会话都在 `voice-core-user`。归属地查询跟用户资料放在一起。以后第三方调用增多，再抽出不依赖用户枚举的 integration。

## APP

端口 8080，上下文 `/app`。房间会话约定见[成员与管理员](../../voice-app/voice-app-web/docs/room-members.md)。

```text
Controller → AuthFacade → Core Service
                ↘ AuthAssembler
```

`LoginDTO`、`RefreshDTO`、`CompleteProfileDTO`、`LoginVO`、`RefreshVO`、`AccountVO` 在 `voice-app-base`。`voice-app-service` 把请求转成 Command，并把 Core 结果转成响应。`voice-app-web` 的 Controller 只保留接口、校验和 OpenAPI。

`LoginContext` 和设备头过滤器在 App。房间内操作由 `@RequireRoomSession` 和 `RoomSessionInterceptor` 生成 `RoomContext`，业务层对受限写操作复核身份。

## Admin

端口 8081，上下文 `/admin`。后台登录使用独立的 `auth:admin:`，权限、菜单、角色、操作审计和登录日志由 Admin 管理。认证版本和权限版本由后台库持久化。

Admin 自己的菜单、角色不放进 Core。用户、房间这类公共规则必须调用 Core，不能在 Admin 再写一套。

## WebSocket

`voice-websocket` 端口 8082，上下文 `/ws`。地址 `wss://{host}/ws/presence`。握手调用 `LoginSessions` 校验 APP Access Token，`renew=false`。在线规则在 Core 的 `UserPresenceService`。协议 JSON 留在本仓库，不进 Core。音频走 Agora。踢人走 `{presence}:kick`。关注和红点推送走 `{presence}:push`。健康检查 `GET /ws/health`。

## Token

App 默认 Access Token 30 分钟，Refresh Token 和登录会话 30 天滑动。旧 Access Token 宽限最多 120 秒。旧 Refresh Token 在 60 秒幂等窗口内只能取回同一次轮换结果。

| 位置 | 职责 |
|---|---|
| voice-common-security | 生成随机 Token、校验格式、计算 SHA-256 |
| voice-core-user | 签发、校验、刷新、续期、宽限、重放、注销、Lua |
| voice-app-web | 登录、刷新、注销接口和 APP 过滤器 |

详细流程见 `voice-core/docs/token-auth.md`。

## 数据

业务库 `voice` 与后台库 `voice_admin` 按职责分开。Admin 操作公共业务时使用业务库事务管理器。启动时不跑数据库迁移。存量库升级见[数据库清单](../../voice-core/docs/upgrade-2026-12-16.md)。

Redis 连接由 Common 统一提供。App 使用 `auth:app:`，Admin 使用 `auth:admin:`，在线状态使用 `{presence}:`，房间状态使用 `{rooms}:`。禁止 `KEYS`、`FLUSHDB`、`FLUSHALL`。

`RedisObjectCache` 通过 `voice-common-base` 复用有效期配置及 `AfterCommit`。它只为当前对象桶指定类型化编解码器，兼容现有 JSON 值，不向缓存写入类名。全局字符串编码、房间 Lua 协议和消息频道保持不变。

每个运行服务自带 `voice-defaults.yml` 和 profile 配置。不要在代码里写密钥。

## 构建

从工作区根目录运行。集成测试使用独立的本机 Redis 实例，将下列 `VOICE_TEST_REDIS_PORT` 设置为该实例的实际端口。

```bash
export JAVA_HOME="$HOME/.local/jdks/jdk-21/Contents/Home"
export PATH="$JAVA_HOME/bin:$HOME/.local/maven/apache-maven-3.9.11/bin:$PATH"
mvn -B -f voice-common/pom.xml -Dmaven.repo.local="$HOME/.m2/repository" install
mvn -B -f voice-core/pom.xml -Dmaven.repo.local="$HOME/.m2/repository" -Dvoice.test.redis.port="${VOICE_TEST_REDIS_PORT:?请先指定独立的本机测试 Redis 端口}" install
mvn -B -f voice-app/pom.xml -Dmaven.repo.local="$HOME/.m2/repository" verify
mvn -B -f voice-admin/pom.xml -Dmaven.repo.local="$HOME/.m2/repository" -Dvoice.test.redis.port="${VOICE_TEST_REDIS_PORT:?请先指定独立的本机测试 Redis 端口}" verify
mvn -B -f voice-websocket/pom.xml -Dmaven.repo.local="$HOME/.m2/repository" -Dvoice.test.redis.port="${VOICE_TEST_REDIS_PORT:?请先指定独立的本机测试 Redis 端口}" verify
```

启动：

```bash
java -jar voice-app/voice-app-web/target/voice-app-web-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
java -jar voice-admin/voice-admin-web/target/voice-admin-web-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
java -jar voice-websocket/target/voice-websocket-1.0.0-SNAPSHOT.jar --spring.profiles.active=local
```

健康检查：`GET /app/health`、`GET /admin/health`、`GET /ws/health`。

## 发布到 GitLab

还没有创建远程仓库，也没有上传。准备好之后：

1. 为五个目录分别建 GitLab 项目。
2. Common 和 Core 发布到 GitLab Maven Package Registry。仓库认证用 CI 变量 `CI_JOB_TOKEN`，不要把令牌写进仓库。
3. 正式版本使用 `1.0.0` 这种固定号，发布后不覆盖。
4. App、Admin、WebSocket 各自生成可执行 JAR，独立部署。
5. 这次不改 Nginx、ALB 和服务器。

## 新增一个业务时

1. 规则放进对应的 Core Service。没有这个模块时再新建，不要先建空模块。
2. APP 或 Admin 增加自己的 Request、Response、Facade、Assembler。
3. Controller 只调用 Facade。
4. 不要让 Core 引用 Request 或 Response。
