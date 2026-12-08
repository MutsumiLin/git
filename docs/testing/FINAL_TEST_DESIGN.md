# 最终测试设计

## 基本路径法
保留既有CarbonCalculator基本路径与活动图，四轮累计覆盖三种模式、上下界、非法方式和规则。第四轮选核销为新增关键操作：格式合法？→本店存在？→REDEEMED？→PENDING？→更新/审计。4个判定构成5条基本路径（V(G)=判定数+1=5，不含框架校验及数据库异常路径）。

|路径|输入或前置|期望|自动化对应|
|---|---|---|---|
|P1非法格式|36个连字符|400、无入账|FinalFulfillmentTest.malformedAndForeignVouchersAreRejected|
|P2非本店/未知|合法格式的其他商户券码|404、无状态变化|同上及CommerceFlowTest|
|P3重复已核销|已REDEEMED券码|200、审计仍1次|uppercaseAndWhitespaceVoucherIsAcceptedAndIdempotent|
|P4已取消|CANCELLED券码|409、无再次扣分|CommerceFlowTest|
|P5首次核销|本店PENDING券码|REDEEMED、一次审计|FinalFulfillmentTest及SettlementFlowTest|

## 等价类与边界
|对象|有效类|无效类/边界|验证|
|---|---|---|---|
|券码|36位UUID、大写、首尾空白|缺字段、空、错误分段、全连字符|400与200/404隔离|
|搜索|空、名称、完整券码，长度64|长度65、通配符、SQL片段|400或字面无匹配，不扩展商户范围|
|分页|page0,size1/100|page-1,size0/101|400，不执行错误范围|
|对账|空库、新行程、已确认清算|账户缺失、余额偏差、明细金额偏差、缺入账|issues准确，不自动修复|
|异常样例|0、1、20条|21条|issues=21，examples=20|
|CSV|中文、换行、逗号、引号、负数|=、+、-、@及前导空白文本公式|文本转义、数值保留|
|权限|运营对账|匿名、市民、商户|401/403|

并发、幂等、超卖、退款、故障回滚和500笔批次边界沿用第三轮测试。测试执行结果见SPRINT4_VERIFICATION.md；本设计不冒充成员个人测试签字。
