# 第四轮E：券码规范化与订单搜索后端

计划交付：核销前统一去除券码首尾空白并转小写，严格验证UUID形状；本店订单支持商品名称或完整券码搜索，处理通配符和长度边界。

实际修改及原因：

1. 新增 `RedemptionService.normalizeCode()`，`preview()` 与 `verify()` 共用：`strip()` → `Locale.ROOT` 小写 → 必须匹配 `8-4-4-4-12` 十六进制 UUID，非法抛 400。原因：两处各写一套判定时，大写券码与首尾空格会导致预览成功、核销失败，抽成一处后规则只有一份。
2. `verify()` 增加"已 REDEEMED 直接返回原订单"分支，不重复写审计；状态非 `PENDING`（已取消）返回 409；正常核销在同一事务写一条 `ORDER_VERIFY` 审计。原因：重复点击或网络重试不能重复核销。
3. 新增 `GET /api/merchant/redemptions/search`（`state` + `q` + 分页）：SQL 固定以 `merchant_id = ?` 开头，`state` 白名单校验，`q` ≤ 64 字符，`LIKE ? ESCAPE '!'` 先转义 `!` 再转义 `%`/`_`，所有值占位符绑定；券码用等值匹配。原因：本店订单需要按商品名或完整券码查找，且 `%`/`_` 必须是普通字符。
4. 新增 `docs/design/FINAL_FULFILLMENT.md`、`docs/models/sprint4/verification-paths.puml` 与 PNG 活动图，说明规范化规则和核销状态机。

本人运行的验证、结果和证据：

本次未启动程序运行，只做了代码静态阅读与逐行走查（本机未准备 Java 21 和第四轮可运行包）；CI 检查结果见本 PR 的 checks 列表。
【若已实际运行：补上命令、环境、输出或截图链接】

接口联调、评审和遗留问题：

- `preview` 与 `verify` 共用规范化，券码判定一致；搜索接口返回 `PageResult`，非法状态值返回 400，`q` 超长返回 400。
- 遗留：LIKE 的匹配与排序依赖数据库字符集排序规则（MySQL 与 H2 下大小写敏感度可能不同）；券码搜索为等值匹配，前端传入带空格的券码依赖后端 `strip`（已处理）。
- 评审：王子林（GitHub @MutsumiLin）

base: main；compare: feat/sprint4-e-fulfillment。只含本人清单文件。保留旧分支和提交作者。
