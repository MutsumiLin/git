# D：商户积分与统计设计

市民 point_account、point_ledger 沿用第二轮。新增 merchant_point_account（商户主键、余额、更新时间）与 merchant_point_ledger（batch_id主键、商户、delta、balance_after、时间），由V7迁移创建。它们是不同主体的账本，清算不再次扣市民积分。

SettlementConfirmed 是E发布的同步事件；D的 MerchantPointService.post 使用 MANDATORY，必须处于调用者事务内，不能异步监听或在提交后再入账。先校验已确认批次和事件一致，再锁商户及账户，检查同批流水、增加余额、插入唯一流水。监听失败向外传播，批次状态、余额、流水和审计一起回滚。

同一商户操作锁顺序为商户→批次/账户→流水。batch_id主键保证每批只入账一次；合法重放返回，不同内容报错。流水的balance_after是当时快照，按 created_at 和 batch_id 倒序显示。

StatisticsService用只读REPEATABLE_READ事务提供一致快照，所有用户/商户编号从登录会话取得。对账公式：市民余额=市民流水净额；商户余额=商户流水净额=已确认批次积分。发现不一致只提示核查，不擅自修改账目。

图见 docs/models/sprint3/merchant-ledger.puml。自动验证由F维护 StatisticsFlowTest、SettlementConsistencyTest；D本人仍需实际运行并记录结果。
