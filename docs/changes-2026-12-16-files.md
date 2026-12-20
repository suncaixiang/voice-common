# 2026-12-16 文件复核索引

[返回五仓变更总览](changes-2026-12-16.md)

此索引用于逐个定位文件。五个仓库未建立 Git 提交基线，不能从未跟踪状态推断所有文件都是新增。没有把构建产物、IDE 文件、凭证和本地配置纳入清单。

拆分前快照可核对到 15 个新增路径、83 个修改路径和 2 个移除的原路径。本次整理涉及 19 个文档或只读检查文件。其余 163 个路径仅通过修改时间筛选，不能用这些数字推算整个开发周期的净新增量。

- **新增、修改、原路径已移除** 均相对于 12 月 16 日 16:58 组件拆分前的 Java 和开发规范快照。新增表示相对该快照出现，原路径移除也可能是重命名或跨模块移动。
- **本轮文档或只读检查** 依据本次整理实际写入的文件列出。
- **时间范围内，待复核** 取自初始需求附件落盘后（12 月 15 日 20:17:55 起）的文件修改时间。可能包含其他操作，也无法追溯此前被删除且没有快照的路径。此类条目只用于定位，不作为净变更或执行证据。

配置加载从 `ConfigCacheRedis` 提取为 `ConfigCacheLoader`，现已移入 Common 的 `RedisObjectCache`。原 App 的 `MediaReviewRetry` 现为 Core 的 `MediaReviewRetryScheduler`。

## 后续统一 JSON 读写

以下改动发生在上述快照统计之后，单独列出，不计入上面的路径数。

- Common 在 [voice-common-base](../voice-common-base/pom.xml) 声明 Jackson 依赖，新增 [JsonUtils](../voice-common-base/src/main/java/com/voice/common/text/JsonUtils.java) 和 [JsonUtilsTest](../voice-common-base/src/test/java/com/voice/common/text/JsonUtilsTest.java)。
- Core 的 [RoomMemberStore（现为 RoomSessionStore）](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomSessionStore.java) 移除本地解析方法。移除 `CacheJson` 和 `CacheJsonTest`，测试迁至 Common 和配置缓存测试。
- [voice-common-redis](../voice-common-redis/pom.xml) 引用 Common Base 的事务回调与配置。[RedisObjectCache](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/RedisObjectCache.java) 和 [CacheValueCodec](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/CacheValueCodec.java) 接管 Banner、国家、敏感词和用户设置的对象读写。参考 [编解码器单测](../voice-common-redis/src/test/java/com/voice/infrastructure/redis/CacheValueCodecTest.java)、[版本隔离测试](../../voice-core/voice-core-config/src/test/java/com/voice/config/cache/ConfigCacheTtlTest.java) 和 [Redis 兼容性测试](../../voice-core/voice-core-config/src/test/java/com/voice/config/cache/ConfigCacheRedisTest.java)。
- Core 还调整了 `PushFrames`、`BizOutboxPublisherImpl`、`IdentityTokenManager`、`AgoraChatRestClient` 和 `AliyunContentSecurityService`。WebSocket 的 `PresenceFrames`、`PresenceRoomListener` 使用相同的读写工具。
- 补充房间脚本、缓存回源、出站重试和心跳帧回归用例，同步五仓研发规范和现有 Redis 规则。

## voice-common

### 生产代码与资源

- [AfterCommit.java](../voice-common-base/src/main/java/com/voice/common/transaction/AfterCommit.java) · `voice-common-base` · 修改
- [BeanCopierUtils.java](../voice-common-base/src/main/java/com/voice/common/bean/BeanCopierUtils.java) · `voice-common-base` · 时间范围内，待复核
- [BearerTokens.java](../voice-common-security/src/main/java/com/voice/common/security/BearerTokens.java) · `voice-common-security` · 新增
- [DistributedLockExecutor.java](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/DistributedLockExecutor.java) · `voice-common-redis` · 新增
- [ErrorCode.java](../voice-common-base/src/main/java/com/voice/common/error/ErrorCode.java) · `voice-common-base` · 时间范围内，待复核
- [GlobalExceptionHandler.java](../voice-common-web/src/main/java/com/voice/infrastructure/web/GlobalExceptionHandler.java) · `voice-common-web` · 时间范围内，待复核
- [ObjectUtils.java](../voice-common-base/src/main/java/com/voice/common/bean/ObjectUtils.java) · `voice-common-base` · 时间范围内，待复核
- [PageParam.java](../voice-common-base/src/main/java/com/voice/common/api/PageParam.java) · `voice-common-base` · 修改
- [RedisBatch.java](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/RedisBatch.java) · `voice-common-redis` · 修改
- [RedisConfig.java](../voice-common-redis/src/main/java/com/voice/infrastructure/config/RedisConfig.java) · `voice-common-redis` · 时间范围内，待复核
- [RedisScripts.java](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/RedisScripts.java) · `voice-common-redis` · 时间范围内，待复核
- [RoomRedisKeys.java](../voice-common-redis/src/main/java/com/voice/infrastructure/redis/RoomRedisKeys.java) · `voice-common-redis` · 时间范围内，待复核
- [TokenCodec.java](../voice-common-security/src/main/java/com/voice/common/security/TokenCodec.java) · `voice-common-security` · 修改

### 测试

- [AfterCommitTest.java](../voice-common-base/src/test/java/com/voice/common/transaction/AfterCommitTest.java) · `voice-common-base` · 新增
- [ObjectCopyTest.java](../voice-common-base/src/test/java/com/voice/common/bean/ObjectCopyTest.java) · `voice-common-base` · 时间范围内，待复核

### 构建依赖

- [pom.xml](../voice-common-base/pom.xml) · `voice-common-base` · 时间范围内，待复核
- [pom.xml](../voice-common-redis/pom.xml) · `voice-common-redis` · 时间范围内，待复核
- [pom.xml](../voice-common-web/pom.xml) · `voice-common-web` · 时间范围内，待复核

### 文档

- [backend-architecture.md](backend-architecture.md) · 本轮文档或只读检查
- [changes-2026-12-16-files.md](changes-2026-12-16-files.md) · 本轮文档或只读检查
- [changes-2026-12-16.md](changes-2026-12-16.md) · 本轮文档或只读检查

### 规范和检查清单

- [00-project.mdc](../.cursor/rules/00-project.mdc) · 时间范围内，待复核
- [01-java-code.mdc](../.cursor/rules/01-java-code.mdc) · 时间范围内，待复核
- [02-architecture.mdc](../.cursor/rules/02-architecture.mdc) · 时间范围内，待复核
- [03-database.mdc](../.cursor/rules/03-database.mdc) · 时间范围内，待复核
- [04-api.mdc](../.cursor/rules/04-api.mdc) · 时间范围内，待复核
- [06-redis.mdc](../.cursor/rules/06-redis.mdc) · 时间范围内，待复核
- [08-development.mdc](../.cursor/rules/08-development.mdc) · 时间范围内，待复核
- [engineering.md](engineering.md) · 修改

## voice-core

### 生产代码与资源

- [AccountServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/AccountServiceImpl.java) · `voice-core-user` · 修改
- [AdminMomentSupport.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/AdminMomentSupport.java) · `voice-core-user` · 修改
- [BannerCache.java](../../voice-core/voice-core-config/src/main/java/com/voice/config/cache/BannerCache.java) · `voice-core-config` · 修改
- [BizOutboxMapper.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/dao/BizOutboxMapper.java) · `voice-core-user` · 时间范围内，待复核
- [BizOutboxPublisher.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/BizOutboxPublisher.java) · `voice-core-user` · 时间范围内，待复核
- [BizOutboxPublisherImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/BizOutboxPublisherImpl.java) · `voice-core-user` · 时间范围内，待复核
- [BizOutboxRetryScheduler.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/BizOutboxRetryScheduler.java) · `voice-core-user` · 时间范围内，待复核
- [ChatTokenPacker.java](../../voice-core/voice-core-infrastructure/src/main/java/com/voice/infrastructure/agora/token/ChatTokenPacker.java) · `voice-core-infrastructure` · 时间范围内，待复核
- `ConfigCacheLoader.java` · `voice-core-config` · 拆分时新增，后续已移至 Common 的 `RedisObjectCache`
- `voice-core/voice-core-config/src/main/java/com/voice/config/cache/ConfigCacheRedis.java` · 原路径已移除
- [CountryCache.java](../../voice-core/voice-core-config/src/main/java/com/voice/config/cache/CountryCache.java) · `voice-core-config` · 修改
- [CountryDatabaseUpdater.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/CountryDatabaseUpdater.java) · `voice-core-user` · 时间范围内，待复核
- [ImAccountServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/im/service/impl/ImAccountServiceImpl.java) · `voice-core-user` · 修改
- [ImChatSupport.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/im/service/impl/ImChatSupport.java) · `voice-core-user` · 修改
- [ImRegisterScheduler.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/im/ImRegisterScheduler.java) · `voice-core-user` · 时间范围内，待复核
- [LoginService.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/LoginService.java) · `voice-core-user` · 时间范围内，待复核
- [LoginServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/LoginServiceImpl.java) · `voice-core-user` · 修改
- [LoginSessionScripts.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/LoginSessionScripts.java) · `voice-core-user` · 时间范围内，待复核
- [LoginSessions.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/LoginSessions.java) · `voice-core-user` · 时间范围内，待复核
- [MediaResourceCommand.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/model/command/MediaResourceCommand.java) · `voice-core-user` · 修改
- [MediaReviewCoordinator.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MediaReviewCoordinator.java) · `voice-core-user` · 新增
- [MediaReviewHandler.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MediaReviewHandler.java) · `voice-core-user` · 新增
- [MediaReviewHandlers.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MediaReviewHandlers.java) · `voice-core-user` · 新增
- [MediaReviewRecordMapper.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/dao/MediaReviewRecordMapper.java) · `voice-core-user` · 时间范围内，待复核
- [MediaReviewRetryScheduler.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/MediaReviewRetryScheduler.java) · `voice-core-user` · 新增
- [MediaReviewService.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/MediaReviewService.java) · `voice-core-user` · 修改
- [MediaReviewServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MediaReviewServiceImpl.java) · `voice-core-user` · 修改
- [MomentRowSupport.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MomentRowSupport.java) · `voice-core-user` · 修改
- [MomentServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MomentServiceImpl.java) · `voice-core-user` · 修改
- [MomentViewSupport.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/MomentViewSupport.java) · `voice-core-user` · 修改
- [OutboxStatus.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/enums/OutboxStatus.java) · `voice-core-user` · 时间范围内，待复核
- [PlatformAvatarImporter.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/PlatformAvatarImporter.java) · `voice-core-user` · 修改
- [PresenceKickNotice.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/model/PresenceKickNotice.java) · `voice-core-user` · 时间范围内，待复核
- [PresenceLua.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/PresenceLua.java) · `voice-core-user` · 时间范围内，待复核
- [PresenceScripts.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/PresenceScripts.java) · `voice-core-user` · 时间范围内，待复核
- [PresenceStore.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/PresenceStore.java) · `voice-core-user` · 时间范围内，待复核
- [RelationStatsSupport.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/RelationStatsSupport.java) · `voice-core-user` · 时间范围内，待复核
- [RoomAccessPolicy.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomAccessPolicy.java) · `voice-core-room` · 新增
- [RoomAdminMapper.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/dao/RoomAdminMapper.java) · `voice-core-room` · 时间范围内，待复核
- [RoomInfoDO.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/dataobject/RoomInfoDO.java) · `voice-core-room` · 修改
- [RoomInfoMapper.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/dao/RoomInfoMapper.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberListView.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/RoomMemberListView.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberOp.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/enums/RoomMemberOp.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberPageView.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/RoomMemberPageView.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberReply.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/enums/RoomMemberReply.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberService.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/RoomMemberService.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberServiceImpl.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomMemberServiceImpl.java) · `voice-core-room` · 修改
- [RoomMemberSnapshot.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomMemberSnapshot.java) · `voice-core-room` · 新增
- [RoomMemberStore.java（现为 RoomSessionStore.java）](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomSessionStore.java) · `voice-core-room` · 时间范围内，待复核
- [RoomMemberView.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/RoomMemberView.java) · `voice-core-room` · 时间范围内，待复核
- [RoomRole.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/enums/RoomRole.java) · `voice-core-room` · 时间范围内，待复核
- [RoomRtc.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomRtc.java) · `voice-core-room` · 时间范围内，待复核
- [RoomService.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/RoomService.java) · `voice-core-room` · 时间范围内，待复核
- [RoomServiceImpl.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/service/impl/RoomServiceImpl.java) · `voice-core-room` · 修改
- [RoomSessionCommand.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/command/RoomSessionCommand.java) · `voice-core-room` · 时间范围内，待复核
- [RoomSessionView.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/RoomSessionView.java) · `voice-core-room` · 时间范围内，待复核
- [RoomView.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/model/RoomView.java) · `voice-core-room` · 时间范围内，待复核
- [RoomViews.java](../../voice-core/voice-core-room/src/main/java/com/voice/room/util/RoomViews.java) · `voice-core-room` · 修改
- [SensitiveWordCache.java](../../voice-core/voice-core-config/src/main/java/com/voice/config/cache/SensitiveWordCache.java) · `voice-core-config` · 修改
- [SessionManager.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/SessionManager.java) · `voice-core-user` · 修改
- [StoredObject.java](../../voice-core/voice-core-infrastructure/src/main/java/com/voice/infrastructure/media/model/StoredObject.java) · `voice-core-infrastructure` · 修改
- [UserAccountMapper.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/dao/UserAccountMapper.java) · `voice-core-user` · 时间范围内，待复核
- [UserImAccountMapper.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/im/dao/UserImAccountMapper.java) · `voice-core-user` · 时间范围内，待复核
- [UserMomentCommentDO.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/dataobject/UserMomentCommentDO.java) · `voice-core-user` · 修改
- [UserMomentDO.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/dataobject/UserMomentDO.java) · `voice-core-user` · 修改
- [UserPresenceService.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/UserPresenceService.java) · `voice-core-user` · 时间范围内，待复核
- [UserPresenceServiceImpl.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/service/impl/UserPresenceServiceImpl.java) · `voice-core-user` · 时间范围内，待复核
- [UserRelationRecalcScheduler.java](../../voice-core/voice-core-user/src/main/java/com/voice/user/manager/UserRelationRecalcScheduler.java) · `voice-core-user` · 时间范围内，待复核
- [UserSettingCache.java](../../voice-core/voice-core-config/src/main/java/com/voice/config/cache/UserSettingCache.java) · `voice-core-config` · 修改
- [room-list.lua](../../voice-core/voice-core-room/src/main/resources/room-list.lua) · `voice-core-room` · 时间范围内，待复核
- [room-members.lua](../../voice-core/voice-core-room/src/main/resources/room-members.lua) · `voice-core-room` · 时间范围内，待复核
- [room-session.lua](../../voice-core/voice-core-room/src/main/resources/room-session.lua) · `voice-core-room` · 时间范围内，待复核

### 测试

- [AdminMomentSupportTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/service/impl/AdminMomentSupportTest.java) · `voice-core-user` · 修改
- [BizOutboxPublisherImplTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/service/impl/BizOutboxPublisherImplTest.java) · `voice-core-user` · 时间范围内，待复核
- [ConfigCacheTtlTest.java](../../voice-core/voice-core-config/src/test/java/com/voice/config/cache/ConfigCacheTtlTest.java) · `voice-core-config` · 修改
- [ImAccountServiceImplTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/im/service/impl/ImAccountServiceImplTest.java) · `voice-core-user` · 时间范围内，待复核
- [LoginServiceImplTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/service/impl/LoginServiceImplTest.java) · `voice-core-user` · 修改
- [LoginSessionsRedisTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/LoginSessionsRedisTest.java) · `voice-core-user` · 修改
- [MediaReviewConcurrencyTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/service/impl/MediaReviewConcurrencyTest.java) · `voice-core-user` · 修改
- [RoomMemberServiceImplTest.java](../../voice-core/voice-core-room/src/test/java/com/voice/room/service/impl/RoomMemberServiceImplTest.java) · `voice-core-room` · 修改
- [RoomMemberStoreTest.java](../../voice-core/voice-core-room/src/test/java/com/voice/room/service/impl/RoomMemberStoreTest.java) · `voice-core-room` · 时间范围内，待复核
- [RoomServiceImplTest.java](../../voice-core/voice-core-room/src/test/java/com/voice/room/service/impl/RoomServiceImplTest.java) · `voice-core-room` · 时间范围内，待复核
- [UserPresenceRedisTest.java](../../voice-core/voice-core-user/src/test/java/com/voice/user/UserPresenceRedisTest.java) · `voice-core-user` · 时间范围内，待复核
- [members.py](../../voice-core/voice-core-room/src/test/redis/members.py) · `voice-core-room` · 时间范围内，待复核

### 数据库脚本

- [check-upgrade-20261216.sql](../../voice-core/docs/check-upgrade-20261216.sql) · 本轮文档或只读检查
- [media.sql](../../voice-core/docs/media.sql) · 时间范围内，待复核
- [relation.sql](../../voice-core/docs/relation.sql) · 时间范围内，待复核
- [room-admin-room-no.sql](../../voice-core/docs/room-admin-room-no.sql) · 时间范围内，待复核
- [room.sql](../../voice-core/docs/room.sql) · 时间范围内，待复核
- [upgrade-reliability.sql](../../voice-core/docs/upgrade-reliability.sql) · 时间范围内，待复核
- [upgrade-review.sql](../../voice-core/docs/upgrade-review.sql) · 时间范围内，待复核

### 文档

- [media-review.md](../../voice-core/docs/media-review.md) · 本轮文档或只读检查
- [presence.md](../../voice-core/docs/presence.md) · 时间范围内，待复核
- [relation.md](../../voice-core/docs/relation.md) · 时间范围内，待复核
- [room.md](../../voice-core/docs/room.md) · 本轮文档或只读检查
- [token-auth.md](../../voice-core/docs/token-auth.md) · 本轮文档或只读检查
- [upgrade-2026-12-16.md](../../voice-core/docs/upgrade-2026-12-16.md) · 本轮文档或只读检查

### 规范和检查清单

- [00-project.mdc](../../voice-core/.cursor/rules/00-project.mdc) · 时间范围内，待复核
- [01-java-code.mdc](../../voice-core/.cursor/rules/01-java-code.mdc) · 时间范围内，待复核
- [02-architecture.mdc](../../voice-core/.cursor/rules/02-architecture.mdc) · 时间范围内，待复核
- [03-database.mdc](../../voice-core/.cursor/rules/03-database.mdc) · 时间范围内，待复核
- [04-api.mdc](../../voice-core/.cursor/rules/04-api.mdc) · 时间范围内，待复核
- [06-redis.mdc](../../voice-core/.cursor/rules/06-redis.mdc) · 时间范围内，待复核
- [08-development.mdc](../../voice-core/.cursor/rules/08-development.mdc) · 时间范围内，待复核
- [engineering.md](../../voice-core/docs/engineering.md) · 修改

## voice-app

### 生产代码与资源

- [AppCorsFilter.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/filter/AppCorsFilter.java) · `voice-app-web` · 时间范围内，待复核
- [AuthFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/auth/facade/AuthFacade.java) · `voice-app-service` · 修改
- [CreateMomentCommentDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/moment/model/request/CreateMomentCommentDTO.java) · `voice-app-base` · 时间范围内，待复核
- [CreateRoomDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/CreateRoomDTO.java) · `voice-app-base` · 时间范围内，待复核
- [CursorParam.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/user/model/request/CursorParam.java) · `voice-app-base` · 时间范围内，待复核
- [DissolveRoomDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/DissolveRoomDTO.java) · `voice-app-base` · 时间范围内，待复核
- [JoinRoomDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/JoinRoomDTO.java) · `voice-app-base` · 时间范围内，待复核
- [LoginContext.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/context/LoginContext.java) · `voice-app-service` · 修改
- [LoginFilter.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/filter/LoginFilter.java) · `voice-app-web` · 修改
- [MediaFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/media/facade/MediaFacade.java) · `voice-app-service` · 修改
- `voice-app/voice-app-web/src/main/java/com/voice/app/MediaReviewRetry.java` · 原路径已移除
- [MomentAssembler.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/moment/facade/MomentAssembler.java) · `voice-app-service` · 修改
- [MomentFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/moment/facade/MomentFacade.java) · `voice-app-service` · 修改
- [PublishMomentDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/moment/model/request/PublishMomentDTO.java) · `voice-app-base` · 时间范围内，待复核
- [RelationAssembler.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/user/assembler/RelationAssembler.java) · `voice-app-service` · 时间范围内，待复核
- [RelationFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/user/facade/RelationFacade.java) · `voice-app-service` · 修改
- [RequireRoomSession.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/RequireRoomSession.java) · `voice-app-web` · 时间范围内，待复核
- [RoomAdminDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/RoomAdminDTO.java) · `voice-app-base` · 时间范围内，待复核
- [RoomAdminListDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/RoomAdminListDTO.java) · `voice-app-base` · 时间范围内，待复核
- [RoomCleanup.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/RoomCleanup.java) · `voice-app-web` · 时间范围内，待复核
- [RoomContext.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/context/RoomContext.java) · `voice-app-service` · 修改
- [RoomController.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/controller/RoomController.java) · `voice-app-web` · 时间范围内，待复核
- [RoomFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/room/facade/RoomFacade.java) · `voice-app-service` · 修改
- [RoomMemberAssembler.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/room/assembler/RoomMemberAssembler.java) · `voice-app-service` · 时间范围内，待复核
- [RoomMemberController.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/controller/RoomMemberController.java) · `voice-app-web` · 时间范围内，待复核
- [RoomMemberFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/room/facade/RoomMemberFacade.java) · `voice-app-service` · 修改
- [RoomMemberListVO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/response/RoomMemberListVO.java) · `voice-app-base` · 时间范围内，待复核
- [RoomMemberQuery.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/RoomMemberQuery.java) · `voice-app-base` · 时间范围内，待复核
- [RoomMemberVO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/response/RoomMemberVO.java) · `voice-app-base` · 时间范围内，待复核
- [RoomSessionConfiguration.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/RoomSessionConfiguration.java) · `voice-app-web` · 时间范围内，待复核
- [RoomSessionController.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/controller/RoomSessionController.java) · `voice-app-web` · 时间范围内，待复核
- [RoomSessionDTO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/request/RoomSessionDTO.java) · `voice-app-base` · 时间范围内，待复核
- [RoomSessionInterceptor.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/module/room/RoomSessionInterceptor.java) · `voice-app-web` · 时间范围内，待复核
- [RoomSessionVO.java](../../voice-app/voice-app-base/src/main/java/com/voice/app/module/room/model/response/RoomSessionVO.java) · `voice-app-base` · 时间范围内，待复核
- [UserFacade.java](../../voice-app/voice-app-service/src/main/java/com/voice/app/module/user/facade/UserFacade.java) · `voice-app-service` · 修改
- [VoiceAppApplication.java](../../voice-app/voice-app-web/src/main/java/com/voice/app/VoiceAppApplication.java) · `voice-app-web` · 修改

### 测试

- [AppCorsFilterTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/filter/AppCorsFilterTest.java) · `voice-app-web` · 时间范围内，待复核
- [ControllerArchitectureTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/ControllerArchitectureTest.java) · `voice-app-web` · 时间范围内，待复核
- [LoginFilterTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/filter/LoginFilterTest.java) · `voice-app-web` · 时间范围内，待复核
- [MomentMappingTest.java](../../voice-app/voice-app-service/src/test/java/com/voice/app/module/moment/facade/MomentMappingTest.java) · `voice-app-service` · 修改
- [RoomCleanupTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/module/room/RoomCleanupTest.java) · `voice-app-web` · 时间范围内，待复核
- [RoomMemberControllerTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/module/room/controller/RoomMemberControllerTest.java) · `voice-app-web` · 时间范围内，待复核
- [RoomMemberFacadeTest.java](../../voice-app/voice-app-service/src/test/java/com/voice/app/module/room/facade/RoomMemberFacadeTest.java) · `voice-app-service` · 修改
- [RoomSessionInterceptorTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/module/room/RoomSessionInterceptorTest.java) · `voice-app-web` · 时间范围内，待复核
- [VoiceAppApplicationTest.java](../../voice-app/voice-app-web/src/test/java/com/voice/app/VoiceAppApplicationTest.java) · `voice-app-web` · 修改

### 构建依赖

- [pom.xml](../../voice-app/voice-app-base/pom.xml) · `voice-app-base` · 时间范围内，待复核

### 文档

- [app-change.md](../../voice-app/voice-app-web/docs/app-change.md) · `voice-app-web` · 本轮文档或只读检查
- [cursor-page.md](../../voice-app/voice-app-web/docs/cursor-page.md) · `voice-app-web` · 本轮文档或只读检查
- [frontend-2026-12-16.md](../../voice-app/voice-app-web/docs/frontend-2026-12-16.md) · `voice-app-web` · 本轮文档或只读检查
- [relation.md](../../voice-app/voice-app-web/docs/relation.md) · `voice-app-web` · 本轮文档或只读检查
- [room-members.md](../../voice-app/docs/room-members.md) · `voice-app/docs` · 时间范围内，待复核
- [room-members.md](../../voice-app/voice-app-web/docs/room-members.md) · `voice-app-web` · 本轮文档或只读检查
- [room.md](../../voice-app/voice-app-web/docs/room.md) · `voice-app-web` · 本轮文档或只读检查
- [token-auth.md](../../voice-app/voice-app-web/docs/token-auth.md) · `voice-app-web` · 本轮文档或只读检查

### 规范和检查清单

- [00-project.mdc](../../voice-app/.cursor/rules/00-project.mdc) · 时间范围内，待复核
- [01-java-code.mdc](../../voice-app/.cursor/rules/01-java-code.mdc) · 时间范围内，待复核
- [02-architecture.mdc](../../voice-app/.cursor/rules/02-architecture.mdc) · 时间范围内，待复核
- [03-database.mdc](../../voice-app/.cursor/rules/03-database.mdc) · 时间范围内，待复核
- [04-api.mdc](../../voice-app/.cursor/rules/04-api.mdc) · 时间范围内，待复核
- [06-redis.mdc](../../voice-app/.cursor/rules/06-redis.mdc) · 时间范围内，待复核
- [08-development.mdc](../../voice-app/.cursor/rules/08-development.mdc) · 时间范围内，待复核
- [engineering.md](../../voice-app/docs/engineering.md) · 修改

## voice-admin

### 生产代码与资源

- [AdminAudit.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/AdminAudit.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminAuthController.java](../../voice-admin/voice-admin-web/src/main/java/com/voice/admin/web/auth/AdminAuthController.java) · `voice-admin-web` · 修改
- [AdminAuthFilter.java](../../voice-admin/voice-admin-web/src/main/java/com/voice/admin/web/auth/AdminAuthFilter.java) · `voice-admin-web` · 修改
- [AdminAuthServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/impl/AdminAuthServiceImpl.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminBannerPageQuery.java](../../voice-admin/voice-admin-base/src/main/java/com/voice/admin/module/config/model/request/AdminBannerPageQuery.java) · `voice-admin-base` · 修改
- [AdminBannerServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/config/service/impl/AdminBannerServiceImpl.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminContext.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/AdminContext.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminCountryServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/config/service/impl/AdminCountryServiceImpl.java) · `voice-admin-service` · 修改
- [AdminDataSourceConfig.java](../../voice-admin/voice-admin-web/src/main/java/com/voice/admin/web/config/AdminDataSourceConfig.java) · `voice-admin-web` · 时间范围内，待复核
- [AdminLogServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/impl/AdminLogServiceImpl.java) · `voice-admin-service` · 修改
- [AdminLoginCommand.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/model/AdminLoginCommand.java) · `voice-admin-service` · 修改
- [AdminLoginDTO.java](../../voice-admin/voice-admin-base/src/main/java/com/voice/admin/module/auth/model/request/AdminLoginDTO.java) · `voice-admin-base` · 修改
- [AdminMediaServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/media/service/impl/AdminMediaServiceImpl.java) · `voice-admin-service` · 修改
- [AdminMenuService.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/AdminMenuService.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminMenuServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/impl/AdminMenuServiceImpl.java) · `voice-admin-service` · 修改
- [AdminMomentServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/user/service/impl/AdminMomentServiceImpl.java) · `voice-admin-service` · 修改
- [AdminOperationLogCommand.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/model/AdminOperationLogCommand.java) · `voice-admin-service` · 修改
- [AdminRedisKeys.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/AdminRedisKeys.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminRoleServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/impl/AdminRoleServiceImpl.java) · `voice-admin-service` · 修改
- [AdminRoomBackgroundPageQuery.java](../../voice-admin/voice-admin-base/src/main/java/com/voice/admin/module/room/model/request/AdminRoomBackgroundPageQuery.java) · `voice-admin-base` · 修改
- [AdminRoomController.java](../../voice-admin/voice-admin-web/src/main/java/com/voice/admin/web/room/AdminRoomController.java) · `voice-admin-web` · 时间范围内，待复核
- [AdminRoomPageQuery.java](../../voice-admin/voice-admin-base/src/main/java/com/voice/admin/module/room/model/request/AdminRoomPageQuery.java) · `voice-admin-base` · 修改
- [AdminRoomService.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/room/service/AdminRoomService.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminRoomServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/room/service/impl/AdminRoomServiceImpl.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminRoomVO.java](../../voice-admin/voice-admin-base/src/main/java/com/voice/admin/module/room/model/response/AdminRoomVO.java) · `voice-admin-base` · 时间范围内，待复核
- [AdminRules.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/AdminRules.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminSensitiveWordServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/config/service/impl/AdminSensitiveWordServiceImpl.java) · `voice-admin-service` · 修改
- [AdminSessions.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/auth/AdminSessions.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminUserServiceImpl.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/service/impl/AdminUserServiceImpl.java) · `voice-admin-service` · 修改
- [AdminViews.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/AdminViews.java) · `voice-admin-service` · 修改
- [PermissionCacheInvalidator.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/PermissionCacheInvalidator.java) · `voice-admin-service` · 新增
- [ProtectedAdminPolicy.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/support/ProtectedAdminPolicy.java) · `voice-admin-service` · 修改
- [SysLinkMapper.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dao/SysLinkMapper.java) · `voice-admin-service` · 时间范围内，待复核
- [SysMenuMapper.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dao/SysMenuMapper.java) · `voice-admin-service` · 时间范围内，待复核
- [SysRoleDO.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dataobject/SysRoleDO.java) · `voice-admin-service` · 修改
- [SysRoleMapper.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dao/SysRoleMapper.java) · `voice-admin-service` · 时间范围内，待复核
- [SysUserDO.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dataobject/SysUserDO.java) · `voice-admin-service` · 时间范围内，待复核
- [SysUserMapper.java](../../voice-admin/voice-admin-service/src/main/java/com/voice/admin/system/dao/SysUserMapper.java) · `voice-admin-service` · 时间范围内，待复核
- [UserLibraryConfig.java](../../voice-admin/voice-admin-web/src/main/java/com/voice/admin/web/config/UserLibraryConfig.java) · `voice-admin-web` · 修改

### 测试

- [AdminAuthControllerTest.java](../../voice-admin/voice-admin-web/src/test/java/com/voice/admin/web/auth/AdminAuthControllerTest.java) · `voice-admin-web` · 新增
- [AdminMappingTest.java](../../voice-admin/voice-admin-service/src/test/java/com/voice/admin/support/AdminMappingTest.java) · `voice-admin-service` · 修改
- [AdminRedisKeysTest.java](../../voice-admin/voice-admin-service/src/test/java/com/voice/admin/support/AdminRedisKeysTest.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminRulesTest.java](../../voice-admin/voice-admin-service/src/test/java/com/voice/admin/support/AdminRulesTest.java) · `voice-admin-service` · 修改
- [AdminSessionsTest.java](../../voice-admin/voice-admin-service/src/test/java/com/voice/admin/auth/AdminSessionsTest.java) · `voice-admin-service` · 时间范围内，待复核
- [AdminUserPageTest.java](../../voice-admin/voice-admin-service/src/test/java/com/voice/admin/system/service/impl/AdminUserPageTest.java) · `voice-admin-service` · 时间范围内，待复核

### 构建依赖

- [pom.xml](../../voice-admin/voice-admin-service/pom.xml) · `voice-admin-service` · 时间范围内，待复核

### 数据库脚本

- [check-upgrade-20261216.sql](../../voice-admin/docs/check-upgrade-20261216.sql) · 本轮文档或只读检查
- [sys-rbac.sql](../../voice-admin/docs/sys-rbac.sql) · 时间范围内，待复核
- [upgrade-rbac.sql](../../voice-admin/docs/upgrade-rbac.sql) · 时间范围内，待复核

### 文档

- [admin-frontend.md](../../voice-admin/docs/admin-frontend.md) · 本轮文档或只读检查

### 规范和检查清单

- [00-project.mdc](../../voice-admin/.cursor/rules/00-project.mdc) · 时间范围内，待复核
- [01-java-code.mdc](../../voice-admin/.cursor/rules/01-java-code.mdc) · 时间范围内，待复核
- [02-architecture.mdc](../../voice-admin/.cursor/rules/02-architecture.mdc) · 时间范围内，待复核
- [03-database.mdc](../../voice-admin/.cursor/rules/03-database.mdc) · 时间范围内，待复核
- [04-api.mdc](../../voice-admin/.cursor/rules/04-api.mdc) · 时间范围内，待复核
- [05-security.mdc](../../voice-admin/.cursor/rules/05-security.mdc) · 时间范围内，待复核
- [06-redis.mdc](../../voice-admin/.cursor/rules/06-redis.mdc) · 时间范围内，待复核
- [08-development.mdc](../../voice-admin/.cursor/rules/08-development.mdc) · 时间范围内，待复核
- [engineering.md](../../voice-admin/docs/engineering.md) · 修改

## voice-websocket

### 生产代码与资源

- [PresenceConnection.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceConnection.java) · 时间范围内，待复核
- [PresenceConnections.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceConnections.java) · 修改
- [PresenceFrameDispatcher.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/handler/PresenceFrameDispatcher.java) · 时间范围内，待复核
- [PresenceFrames.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceFrames.java) · 时间范围内，待复核
- [PresenceHandshakeInterceptor.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceHandshakeInterceptor.java) · 修改
- [PresenceKickListener.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceKickListener.java) · 时间范围内，待复核
- [PresencePushListener.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresencePushListener.java) · 时间范围内，待复核
- [PresenceRoomListener.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceRoomListener.java) · 修改
- [PresenceWebSocketHandler.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/PresenceWebSocketHandler.java) · 修改
- [RoomRouteRegistry.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/RoomRouteRegistry.java) · 新增
- [RoomRouteSynchronizer.java](../../voice-websocket/src/main/java/com/voice/websocket/presence/RoomRouteSynchronizer.java) · 新增

### 测试

- [PresenceConnectionsTest.java](../../voice-websocket/src/test/java/com/voice/websocket/presence/PresenceConnectionsTest.java) · 修改
- [PresenceHandshakeInterceptorTest.java](../../voice-websocket/src/test/java/com/voice/websocket/presence/PresenceHandshakeInterceptorTest.java) · 修改
- [PresenceTopicTest.java](../../voice-websocket/src/test/java/com/voice/websocket/presence/PresenceTopicTest.java) · 修改
- [RoomRouteSynchronizerTest.java](../../voice-websocket/src/test/java/com/voice/websocket/presence/RoomRouteSynchronizerTest.java) · 新增

### 文档

- [ws-presence-client.md](../../voice-websocket/docs/ws-presence-client.md) · 本轮文档或只读检查
- [ws-presence.md](../../voice-websocket/docs/ws-presence.md) · 本轮文档或只读检查

### 规范和检查清单

- [engineering.md](../../voice-websocket/docs/engineering.md) · 修改

## 工作区

### 规范和检查清单

- [00-project.mdc](../../.cursor/rules/00-project.mdc) · 时间范围内，待复核
- [01-java-code.mdc](../../.cursor/rules/01-java-code.mdc) · 时间范围内，待复核
- [02-architecture.mdc](../../.cursor/rules/02-architecture.mdc) · 时间范围内，待复核
- [03-database.mdc](../../.cursor/rules/03-database.mdc) · 时间范围内，待复核
- [04-api.mdc](../../.cursor/rules/04-api.mdc) · 时间范围内，待复核
- [06-redis.mdc](../../.cursor/rules/06-redis.mdc) · 时间范围内，待复核
- [08-development.mdc](../../.cursor/rules/08-development.mdc) · 时间范围内，待复核
- [AGENTS.md](../../AGENTS.md) · 时间范围内，待复核
- [Java代码检查清单.csv](../../Java代码检查清单.csv) · 时间范围内，待复核
