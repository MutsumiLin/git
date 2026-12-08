# 最终需求与指导书对应

沿用指导书碳中和城市绿色出行积分选题；六人组已由教师同意。系统采用分层前后端架构，同事务应用事件连接行程、积分、兑换和清算。最终部署把Vue生产资源放入Spring Boot jar，不改变API分层。

|需求/课程材料|实现或文档|验收证据位置|
|---|---|---|
|公交、地铁、骑行模拟上报|trip、CarbonCalculator、DashboardView|TripFlowIntegrationTest、CarbonCalculatorTest|
|碳减排核算与历史规则|carbon_rule_version及行程快照|RulePublicationTest、旧版模型calculator-paths|
|积分奖励、消费、退款|PointWalletService、同步事件|CommerceFlowTest、并发和回滚测试|
|商品、核销、积分清算|Catalog、Redemption、Settlement、MerchantPoint|SettlementFlowTest、SettlementConsistencyTest|
|统计和一致性|StatisticsService、ReconciliationService|StatisticsFlowTest、FinalReconciliationTest|
|需求分析与问题模型|docs/requirements及docs/models中的用例、域模型、故事地图|各轮保留材料、个人理解记录|
|设计模型|各轮健壮图、顺序图、类图、活动图、包图、部署图|最终sprint4部署/对账/核销/包图与旧版业务模型|
|测试方法|docs/testing/FINAL_TEST_DESIGN.md|基本路径、等价类、边界、并发、回滚|
|软件实现与部署|可运行jar、build-final.ps1、FINAL_RUNBOOK|真实浏览器截图、升级和重启记录|
|协作、个人总结与AI说明|个人清单、本人PR、AI_USAGE_SPRINT4|需成员实际填写，不预造贡献率或教师签名|

四轮交付功能演进：1行程积分与浏览；2兑换取消、库存及核销；3统计与商户清算；4最终可用性、对账、部署及验收。实验报告仍须按指导书附录另行整理，本包不是报告替代品。
