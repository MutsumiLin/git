# 第三轮新增接口

统一响应仍为 `{code,message,data}`。写操作必须带会话与 CSRF 请求头，前端通过 `/api/auth/csrf` 获取。查询页返回 `{items,page,size,total}`；page≥0，1≤size≤100，默认10或20。

|方法与路径|角色|输入/输出|
|---|---|---|
|GET /api/me|三类已登录角色|恢复当前会话身份；市民业务子路径继续只向USER开放|
|GET /api/me/statistics|USER|balance、ledgerBalance、consistent、tripCount、savedCarbonKg、modes[]、days[]|
|GET /api/merchant/redemptions/preview|MERCHANT|verifyCode；返回本店订单快照，不改变状态|
|GET /api/merchant/redemptions/search|MERCHANT|state可空或PENDING/REDEEMED/CANCELLED，page、size；返回本店订单页|
|POST /api/merchant/redemptions/verify|MERCHANT|沿用第二轮，`{verifyCode}`；首次及重复核销均返回同一订单|
|GET /api/admin/settlement-merchants|ADMIN|`[{id,name}]`有效商户选项|
|GET /api/admin/settlements|ADMIN|全部批次分页|
|POST /api/admin/settlements|ADMIN|`{merchantId,clientRequestId,cutoffDay:"YYYY-MM-DD"}`；首次201，重试200；`{duplicate,batch}`|
|GET /api/admin/settlements/{id}|ADMIN|`{batch,items}`，最多500笔订单快照明细|
|POST /api/admin/settlements/{id}/confirm|ADMIN|无JSON请求体；返回确认后的批次；重复确认不再入账|
|GET /api/merchant/settlements|MERCHANT|本店批次分页|
|GET /api/merchant/settlements/{id}|MERCHANT|本店批次明细；他店404|
|GET /api/merchant/statistics|MERCHANT|订单状态计数、unbatchedPoints、account对账|
|GET /api/merchant/point-ledger|MERCHANT|本店账本页：batchId、delta、balanceAfter、createdAt|
|GET /api/admin/statistics|ADMIN|行程、减排、市民和订单计数，以及未建批/草稿/已入账积分|
|GET /api/admin/audit-logs|ADMIN|审计页：id、actor、action、target、createdAt|

时间戳使用UTC偏移，页面按浏览器本地时间显示；截止日期始终明确标为UTC。截止当日包含至次日00:00之前的核销记录。清算请求示例：

```json
{"merchantId":1,"clientRequestId":"replace-with-a-real-uuid","cutoffDay":"2026-12-01"}
```

示例日期仅说明格式，实际使用当日或更早日期。错误：400无效输入/分页/未来日期；401未登录；403角色或CSRF错误；404他店记录或对象不存在；409没有可清算订单、编号内容冲突或批次合计不一致；500内部故障（事务整体回滚）。

统计中的未建批积分只统计已核销且无 settlement_item 的订单；草稿积分按 DRAFT 批次统计；已入账积分从商户流水求和。不能把市民余额直接当成商户余额。
