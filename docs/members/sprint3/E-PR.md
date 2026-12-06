# PR说明草稿：清算与核销后端

完成第三轮清算与核销后端，具体文件见 E-files.txt。

- 本人实际修改与原因：新增 SettlementService / SettlementController 实现批次创建、确认、
  分页查询与详情；补充 RedemptionService / RedemptionController 的核销确认逻辑与参数校验；
  新增 SettlementConfirmed 事件与 V6 迁移脚本，以及对应的设计文档和模型图。
  原因：完成第三轮清算与核销功能。
- 本人运行的检查与实际结果：在完整源码包中编译通过；按 E.md 步骤核对 create / confirm
  在并发、重试、500 笔上限与 UTC 截止日等边界下的行为；自动化测试由 F 统一提交运行。
- 与其他成员接口联调与依赖：核销结果通过 SettlementConfirmed 事件供 D 的三端统计读取；
  合并后由 F 运行 SettlementFlowTest 及并发/故障测试。
- 互审发现、修复与复测：待互审后填写。

base：main；compare：feat/sprint3-e-settlement。
