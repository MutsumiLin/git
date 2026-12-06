# 第三轮测试设计

在第二轮测试基础上新增，测试代码由F统一提交，权限回归由A提交，前端请求恢复测试由C提交。测试库必须独立，MySQL名称以_test结尾。reset只作用于指定测试库，禁止使用真实业务库。

## 基本路径

确认清算的判定节点：①批次存在；②是否已确认；③明细数与积分是否一致；④事件监听是否成功。按四个二元判定简化控制流，独立路径数V(G)=5。

|路径|操作与预期|自动证据|
|---|---|---|
|P1|有效草稿、合计一致、事件成功→状态/余额/流水/审计一起提交|redeemedOrderIsBatchedAndConfirmedExactlyOnce|
|P2|已经确认→直接返回，无重复入账|同上及concurrentConfirmationsPostOnlyOneMerchantLedgerEntry|
|P3|明细合计不一致→409，仍为草稿|inconsistentBatchTotalCannotBePosted|
|P4|批次不存在→404，无新增账目|missingBatchReturns404WithoutPostingAnything|
|P5|账本写入后模拟监听失败→500，整体回滚；关闭故障后可重试|failedConfirmationRollsBackBatchLedgerAndAccountThenCanRetry|

P4在SettlementFlowTest中分别检查运营读取和确认未知批次均返回404，且账本无新增。

## 等价类与边界

|输入/状态|有效类|无效类/边界|预期|
|---|---|---|---|
|商户|有效ACTIVE商户|0、未知ID、其他商户查看|400/404，无越权|
|请求编号|8—64位合法字符|7位、65位、空、同编号不同截止日|400或409|
|截止日|过去/UTC今天|缺失、未来|400；仅归集截止日前已核销订单|
|订单|REDEEMED未归集|PENDING、CANCELLED、已经归集|不会错误清算|
|每批笔数|1、500|0、503笔输入|0返回409；503分成500与3|
|分页|page=0、size=1/100|page=-1、size=0/101|400|
|确认|初次、同批重试、并发6次|合计破坏、监听故障|只入账一次或整体回滚|
|界面重试|丢失响应后刷新|修改请求内容/生成新编号|恢复原参数，服务返回同一批次|
|账目|三方金额一致|人工破坏余额|只报告异常，不自动修账|

自动结果见SPRINT3_VERIFICATION.md和sprint3-verification.json。此表是设计，不把未实际运行的成员手工用例写成通过。
