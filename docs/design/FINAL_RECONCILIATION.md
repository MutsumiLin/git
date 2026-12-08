# 全局对账设计（D）

ReconciliationController → ReconciliationService → JdbcTemplate。独立只读事务使用REPEATABLE_READ，三类统计从一个数据库快照读取，避免逐条查询跨事务看到不同时间的余额与流水。SQL参数中的业务数据不拼接；内部固定表名及固定SELECT组合。

市民：USER数量为checked，缺少point_account或余额不等于point_ledger.delta合计为异常。商户：无账本且无清算时按0，account、ledger、CONFIRMED batch总额不一致为异常。批次：明细数量/积分和、入账流水商户与金额、订单状态商户和金额均应匹配。

每类先COUNT全部异常，再按id返回20个样例，避免把“只显示20条”误认为“只有20条异常”。任何异常都不修改余额、历史流水或订单；排查时保存编号、检查时间、日志和数据库备份。大型数据量下聚合可能变慢，本课程版未做离线对账任务，也未宣称生产规模性能。
