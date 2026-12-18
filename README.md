# voice-common

公共技术组件。普通 JAR，不能单独启动。

模块：`voice-common-bom`、`voice-common-base`、`voice-common-web`、`voice-common-redis`、`voice-common-security`。

```bash
mvn -B install
```

其他仓库通过 `voice-common-bom` 对齐版本。本地版本是 `1.0.0-SNAPSHOT`。正式发布不用 SNAPSHOT。

仓库说明见 `docs/backend-architecture.md`。
