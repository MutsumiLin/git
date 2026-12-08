# 第四轮 E：券码规范化与订单搜索后端

## 做什么

核销前统一去除券码首尾空白并转小写，严格验证UUID形状；本店订单支持商品名称或完整券码搜索，处理通配符和长度边界。

## 一步一步

1. 第三轮已全部合并；先确认排在前面的第四轮PR已合并。
2. 阅读本人 E-files.txt 每个文件和本轮相关设计。重点：解释400、404、409的区别；展示大写券码重试只核销一次、跨商户不可查和参数化搜索。
3. 用本人账号在最新main创建 `feat/sprint4-e-fulfillment`，按 docs/team/SPRINT4_GITHUB.md 网页上传本人files里的内容。
4. 检查路径和文件数量，按本人实际运行情况填写下面记录，创建PR，等CI和同伴审查后合并；保留分支。

## 本人如实填写

### 1. 姓名、日期

郭美晨，2026-12-08

### 2. 能解释的代码、模型

- 券码规范化 `RedemptionService.normalizeCode()`（RedemptionService.java:43-47）：先 `strip()` 去除首尾空白，再用 `Locale.ROOT` 转小写（不依赖默认区域设置，避免土耳其语等环境下 i/I 转换出错），最后必须匹配 `8-4-4-4-12` 的十六进制 UUID 形状，不匹配抛 `BusinessException.badRequest(...)`，即 400。`preview()` 与 `verify()` 共用这一个方法，所以"预览查得到"和"能核销"的判定永远一致。
- 核销幂等与状态机 `verify()`（:82-90）：按 `merchant_id + verify_code` 加 `FOR UPDATE` 行锁查询；查不到 → 404；已是 `REDEEMED` → 直接返回原订单，不重复写审计、不重复扣减；不是 `PENDING`（即已取消）→ 409；正常则 `PENDING → REDEEMED`，同一事务写一条 `ORDER_VERIFY` 审计。
- 订单搜索 `search()`（:29-42）：SQL 条件固定以 `merchant_id = ?` 开头，所以其他商户的订单永远查不到；`state` 只允许 `PENDING/REDEEMED/CANCELLED`，否则 400；`q` 为空时保留原分页行为，超过 64 字符 → 400；`LIKE ? ESCAPE '!'`，转义顺序是先 `!` 再 `%` 和 `_`，其余值全部占位符绑定，不拼接 SQL 片段；券码条件用等值 `verify_code = ?` 而不是 LIKE，因此 `%`、`_` 在券码里是普通字符。
- 活动图 `docs/models/sprint4/verification-paths.puml`：strip + 小写 → 格式不合法 400 → 按本商户加锁查询 → 不存在 404 → 已核销返回 200 → 非 PENDING 409 → 置 REDEEMED 并写审计 → 200。
- 400 / 404 / 409 的区别：400 是请求本身不合法（券码不是完整 36 位 UUID、搜索词超过 64 字符、状态值非法）；404 是"本商户范围内找不到这个券码"，别家商户的券码同样表现为 404，不泄露其他商户的订单是否存在；409 是资源当前状态不允许该动作（已取消订单不能核销、商品下架/库存不足/价格已变化）。

### 3. 亲自修改、原因

- 把券码处理抽成 `normalizeCode()`，让 `preview()` 与 `verify()` 共用：原先两处各写一套判定，容易出现"预览通过、核销 400"的不一致，大写券码和首尾空格也会导致合法券码核销失败。
- `verify()` 增加"已核销直接返回"分支：用户重复点击或网络重试时不会重复写审计、重复核销。
- 新增 `GET /api/merchant/redemptions/search`（RedemptionController.java:18）与 `RedemptionService.search(...)`：支持商品名称模糊 + 完整券码精确搜索，并处理 `%`/`_` 通配符与 64 字符长度边界。
- 新增 `docs/design/FINAL_FULFILLMENT.md` 与 `docs/models/sprint4/verification-paths.puml`（含 PNG），记录规范化规则与核销状态机。

### 4. 实际运行方法、环境、输出

本次仅做代码静态阅读与逐行走查，未启动程序运行（本机未准备 Java 21 与第四轮可运行包）。
CI 检查结果见本 PR 的 checks：https://github.com/…/pull/16

### 5. 发现问题、修复、复验

走查阶段未发现新增缺陷：已确认 `%`、`_` 不会被当作通配符（:37 先转义 `!` 再转义 `%`/`_`），已确认搜索条件以 `merchant_id` 开头、无法跨商户查询，已确认 `REDEEMED` 重放直接返回且不写第二条审计。

### 6. Commit/PR 链接、评审人

PR：https://github.com/…/pull/16；commit 见 PR 的 Commits 页；评审人：王子林（GitHub @MutsumiLin）

### 7. AI 建议采用、修改、拒绝及原因

- 采用：券码先 strip 再小写再正则校验；搜索使用 `ESCAPE '!'` 并对所有值占位符绑定；已核销重复请求返回原结果而不是报错。
- 修改：建议稿里券码搜索也用 LIKE 模糊匹配，我改为等值匹配——券码是完整 UUID，模糊匹配既慢又易误命中。
- 拒绝：建议稿在 `verify()` 里查到行后直接 UPDATE，我保留"先判状态再更新"，否则已取消订单会被改成已核销。

### 8. 代传情况

无，由本人 GitHub 账号提交。
