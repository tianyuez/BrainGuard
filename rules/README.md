# BrainGuard 规则

主项目仓库（源码 / APK / 文档）：

```
https://github.com/tianyuez/BrainGuard
```

规则订阅仓库：

```
https://github.com/tianyuez/gkd-rules
```

App 内置订阅地址（硬编码，App 内不可编辑）：

```
https://cdn.jsdelivr.net/gh/tianyuez/gkd-rules@main/rules2.json5
```

本目录的 `gkd-rules.json5` 是当前规则备份（v23，id `2026121101`），
与规则仓库中的 `rules2.json5` 保持一致。`rules.json5` / `gkd-rules.json5`
是规则仓库保留的兼容文件名，内容同步为同一份规则。

## 调整屏蔽范围

App 内没有设置页，订阅和规则都被锁定，想改规则只能改配置文件：

1. 修改规则文件（`rules/gkd-rules.json5` 或订阅仓库中的 `rules2.json5`）：
   - 去掉某个 App：删除 `apps` 中对应的整个 `{ id: '...', groups: [...] }` 项
   - 去掉某条规则：删除对应 `group` 或其中的 `rule`
   - 去掉全局兜底：删除 `globalGroups` 整个数组
   - 新增 App / 关键词：仿照现有项添加 `id`、`groups`（`activityIds` 或 `matches` 选择器，`action: 'back'`）
2. **把 `version` 加 1**，`id` 保持 `2026121101` 不变
3. push 到 `tianyuez/gkd-rules` 的 `main` 分支
4. App 会在下一次自动检查时拉取（启动 / 回桌面 / 每小时 tick，实际间隔为每天一次；
   jsDelivr 分支缓存最长约 12 小时，检查前会 best-effort 请求 purge）

如果改的是本地文件而希望立刻生效，需要自行重新编译 APK 并替换源码中
`HardcodedSubscription.kt` 的订阅地址（或把规则放到自己的仓库/CDN）。
