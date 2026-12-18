# 质量基线

2026-12-08。本文件只记录现状。重复实现、超长方法、架构和并发问题没有改。

本地命令使用 JDK 21.0.13.1 与 Maven 3.9.11。`mvn -B verify` 通过。测试：`voice-common-base` 3 个，`voice-common-web` 3 个，均失败 0。`voice-common-redis`、`voice-common-security` 没有测试。随后执行了 `mvn -B install -DskipTests`，这次安装没有再跑测试。

## 门禁

`verify` 上挂着 Checkstyle 10.21.4、PMD 7.7.0（含 CPD，最少 100 个 token）、SpotBugs 4.9.3。属性 `quality.enforce` 默认为 `true`。

存量违规按下面的粒度写入基线，规则本身开着。新文件没有对应条目。

| 工具 | 基线粒度 | 本仓库条目 |
|---|---|---|
| Checkstyle | 文件 + 检查 | 23 |
| PMD | 全类名 + 规则 | 8 个类，11 条违规 |
| CPD | 一组重复文件 | 0。100 token 下没有重复 |
| SpotBugs | 类 + 缺陷模式 | 2 个类，4 条缺陷 |

引入基线前，Checkstyle 64 条：`JavadocVariable` 43，`MissingJavadocMethod` 19，`ConstantName` 2。PMD 11 条。SpotBugs 原始报告 22 条，其中 18 条是 Lombok 生成的 `get`/`set` 访问器。

旧文件上同一检查或同一规则的新增违规仍被豁免。

Checkstyle 10.21.4 的 `JavadocVariable` 不接受记录组件这个 token，记录组件的字段注释没有被这条规则检查。

SpotBugs 4.9 的 `Annotation` 过滤只认类上的注解。Lombok 把 `lombok.Generated` 标在方法上，所以 `EI_EXPOSE_REP`、`EI_EXPOSE_REP2` 按 `get`/`set`/`is` 方法名排除。手写的同名访问器也不会被这两条规则拦住。记录组件的访问器没有这三个前缀，走基线。

本仓库没有 `com.voice.app`、`com.voice.admin` 代码，没有加 ArchUnit。

## 重复实现

CPD（100 token）为 0。按去掉空行和注释后的 12 行窗口扫描主源码，本仓库没有跨文件重复。

## 超长方法与复杂度

PMD 的 `NcssCount`（方法默认阈值 100）没有违规。按花括号扫描、签名行带访问修饰符的方法，没有达到 40 行的。

PMD 其余违规已进基线，不改代码：

- `BizException`、`ErrorCode`：字段名和访问器同名。
- `CursorCodec.decode`：新异常没有带上原异常栈。
- `VoiceProperties` 的 `Docs.enabled`、`Auth.allowDevAdapter`、`Security.trustForwarded`：布尔字段写成了 `= false`。
- `CompatibleKnife4jOpenApiCustomizer` 两处 `HashMap`。
- `RedisConfig`：默认地址写成了字面 IP。

## 架构

公共技术组件留在本仓库。分页记录 `OffsetPage`、`PageResult` 的 `items` 直接保存并返回调用方传入的 `List`，SpotBugs 记为 `EI_EXPOSE_REP`、`EI_EXPOSE_REP2`，已按类进基线。

## 并发

`CompatibleKnife4jOpenApiCustomizer` 使用普通 `HashMap` 组装文档分组，PMD 报了 `UseConcurrentHashMap`。当前只在启动时改文档，没有改成并发容器。

`RedisConfig` 按 Spring Redis 配置创建单机连接。基线里没有 `KEYS`、`FLUSHDB`、`FLUSHALL`。

## 未解决

- 上面列出的 PMD、Checkstyle、SpotBugs 存量都还在，只是不再让 `verify` 失败。
- 业务字段和方法的中文注释没有补全。本批只补了实体、请求、响应、命令、枚举，以及原先只有 `@author` 的类型职责。
- 记录组件字段注释不在 Checkstyle 的检查范围内。
- Lombok 访问器的 SpotBugs 排除按方法名生效，手写 `get`/`set`/`is` 同样被排除。
