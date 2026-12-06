# D：第三轮积分账本与三端统计后端

分支：`feat/sprint3-d-statistics`。本轮只提交同目录D-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 阅读V7及MerchantPointService，画出事件→批次校验→商户锁→账户→唯一流水的执行链。
2. 解释MANDATORY与同步监听如何使确认失败时全部回滚，不能改成异步后仍宣称强一致。
3. 核对StatisticsService各SQL的会话范围、UTC日期与只读快照；用真实数据核算三个对账数。
4. F代码合并后运行StatisticsFlowTest、SettlementConsistencyTest；阅读测试并记录自己的实际结果。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/D-files.txt
git diff --cached --stat
git commit -m "feat(points): add merchant ledger and role statistics"
git push -u origin feat/sprint3-d-statistics
```

## 本人据实填写（工具没有代填）

- 姓名、日期：待本人填写。
- 阅读并能解释的代码/图：待本人填写。
- 本人实际修改、原因：待本人填写。
- 实际运行命令、结果与证据：待本人填写。
- commit、PR链接及互审人：待本人填写。
- 互审发现与修复复测：待本人填写。
- AI建议的采用、修改、否决与理由：待本人填写。

指导书要求的个人总结与贡献比例基于真实记录另行完成，不复制工具生成的验证记录充当本人实验结果。
