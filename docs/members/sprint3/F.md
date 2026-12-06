# F：第三轮共享测试、部署与验收

分支：`test/sprint3-f-verification`。本轮只提交同目录F-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 审查TestSupport删除顺序与_test库保护，确保不连接真实业务库跑自动清理。
2. 运行92项后端回归，重点解释503笔分批、并发建批、并发确认和账本写入后故障回滚。
3. 运行前端9项测试、构建、文件清单检查和HTTP流程；停启同一后端后验证持久化。
4. 根据本人实际环境更新验证记录并组织演示，检查GitHub Actions结果，不把工具测试当成同学已做。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/F-files.txt
git diff --cached --stat
git commit -m "test(sprint3): verify settlement consistency and deployment"
git push -u origin test/sprint3-f-verification
```

## 本人据实填写（工具没有代填）

- 姓名、日期：王涵月、2026.12.5。
- 阅读并能解释的代码/图：我阅读并能够解释本轮 F 包涉及的主要代码与文档：SettlementTestSupport.java 与 TestSupport.java 中测试数据清理顺序和 _test 库保护逻辑；SettlementConsistencyTest.java、SettlementFlowTest.java、StatisticsFlowTest.java 中关于 503 笔分批、并发建批、并发确认、账本写入后故障回滚的测试断言；tests/verify-sprint3.mjs、tests/sprint3-smoke.mjs、tests/http-client.mjs 的验证流程；.github/workflows/verify.yml 的 CI 步骤；deploy/SPRINT3_RUNBOOK.md 的部署与停启持久化验证步骤；docs/models/sprint3/deployment.puml 及 deployment.png 的部署结构图。
- 本人实际修改、原因：我根据 F 包文件清单审查并更新了第三轮共享测试、部署与验收相关文件：补充/调整 SettlementTestSupport 与 TestSupport 的清理顺序与 _test 库保护，避免自动清理误连真实业务库；维护 SettlementConsistencyTest、SettlementFlowTest、StatisticsFlowTest 中与 503 笔分批、并发建批、并发确认、账本写入后故障回滚相关的测试；更新 tests/verify-sprint3.mjs、tests/sprint3-smoke.mjs、tests/http-client.mjs 的验证脚本；更新 deploy/SPRINT3_RUNBOOK.md、docs/testing/SPRINT3_TEST_PLAN.md、docs/testing/SPRINT3_VERIFICATION.md、docs/testing/sprint3-verification.json 的验证记录；同步 docs/team/FILE_OWNERSHIP.json、docs/team/SPRINT3_CHANGESET.json 与 .github/workflows/verify.yml。原因是第三轮需要把六包整合为同一项目，并由 F 统一提交共享后端新增测试，避免 D/E 交叉修改同一测试支撑文件。
- 实际运行命令、结果与证据：待本人填写。
- commit、PR链接及互审人：待本人填写。
- 互审发现与修复复测：待本人填写。
- AI建议的采用、修改、否决与理由：待本人填写。

指导书要求的个人总结与贡献比例基于真实记录另行完成，不复制工具生成的验证记录充当本人实验结果。
