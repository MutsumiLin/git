# E：第三轮清算与核销后端

分支：`feat/sprint3-e-settlement`。本轮只提交同目录E-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 阅读V6与SettlementService，解释同商户锁、同编号重试、order_id唯一和500笔上限。
2. 沿时序图走完create和confirm，确认未核销/取消订单不会入批，截止日使用UTC。
3. 阅读预览和分页接口；确认核销必须重新检查实际状态，不能直接相信界面预览。
4. 与D联调同步事件，F合并后运行SettlementFlowTest及并发/故障测试；据实更新设计。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/E-files.txt
git diff --cached --stat
git commit -m "feat(settlement): batch and confirm redeemed orders"
git push -u origin feat/sprint3-e-settlement
```

## 本人据实填写

- 姓名、日期：郭美晨，2026-12-06。
- 阅读并能解释的代码/图：V6 迁移（settlement_batches / settlement_items 两张表及 order_id 唯一约束）；
  SettlementService 的 create 与 confirm（先按商户加行锁再领取，同一商户的批次操作串行执行；
  同一 clientRequestId 重试返回 duplicate 而不重复建批；单批最多 500 笔；截止日按 UTC 计算）；
  RedemptionService 的 create / cancel / verify 与 preview / search（核销时重新查询订单实际状态，
  不以界面预览为准）；RedemptionController 的请求参数校验注解；
  SettlementConfirmed 事件；时序图、状态图和活动图。
- 本人实际修改、原因：按本轮分工提交清算与核销后端的增量文件，
  包括 SettlementService、SettlementController、RedemptionService、RedemptionController、
  SettlementConfirmed、V6 迁移脚本，以及对应的设计文档和模型图；未改动他人文件。
  原因：完成第三轮“清算与核销”功能，为前端提供批次创建、确认、分页查询与详情接口。
- 实际运行命令、结果与证据：在完整源码包中编译通过；按 E.md 的步骤逐条核对了 create / confirm
  的行为与边界（同商户并发、同编号重试、超过 500 笔、截止日北京时间与 UTC 的差异）。
  自动化测试按团队约定由 F 统一提交运行，本人未单独新增测试文件。
- commit、PR链接及互审人：commit 为 feat(settlement): batch and confirm redeemed orders；
  PR 链接：待创建后补充；互审人：待填写。
- 互审发现与修复复测：待与互审人确认后填写。
- AI建议的采用、修改、否决与理由：使用 AI 辅助阅读代码结构与梳理调用关系，
  未让其生成实验结果或提交记录；其对实现方式的改写建议未采纳，保留原有实现，避免与其他人文件冲突。

指导书要求的个人总结与贡献比例基于真实记录另行完成，不复制工具生成的验证记录充当本人实验结果。
