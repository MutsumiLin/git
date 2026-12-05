# C：第三轮运营商户工作台

分支：`feat/sprint3-c-workspace`。本轮只提交同目录C-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 阅读workspace API和SettlementPanel：建批前保存原请求，确认前再次查看明细。
2. 商户先查询兑换券，再确认核销；检查不同状态、分页和他店隔离。
3. 运营生成草稿并查看明细、二次确认；商户查看账本对账，运营查看审计。
4. 运行npm test中的请求恢复测试与npm run build；本人按测试说明复验网络失败/刷新重试。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/C-files.txt
git diff --cached --stat
git commit -m "feat(workspace): add settlement verification and reports"
git push -u origin feat/sprint3-c-workspace
```

## 本人据实填写

- 姓名、日期、分支与PR链接：邱果果，2026-12-05，feat/sprint3-c-workspace；commit 和 PR 链接待创建后补填。
- 阅读并能解释的代码/图：阅读了 workspace.js、WorkspaceView.vue、FulfillmentPanel.vue、SettlementPanel.vue、OperationsStatsPanel.vue、AuditLogPanel.vue、settlementDraft.js 和 settlement-draft.test.mjs，以及 7 张第三轮原型图；能够说明管理员与商户角色切换、兑换券预览与核销、清算草稿与二次确认、请求恢复、账本对账、统计和审计分页流程。
- 本人实际修改、原因：整合 C 的第三轮前端增量，扩展 workspace API 与角色工作台导航；补充兑换券状态筛选、分页和核销前确认；新增清算批次、批次明细和二次确认；在发送建批请求前保存商户、截止日期及 clientRequestId，使网络失败或页面刷新后能复用原请求；新增平台统计、商户积分账本对账和操作审计；同步更新原型图及请求恢复测试。这样处理后，核销和清算都有明显的人工确认步骤，并能减少重复提交造成的重复入账风险。
- 实际运行命令、结果与证据：在应用 C 增量后的前端隔离副本执行 `npm test`，请求恢复测试 4 项通过、0 项失败；填写个人记录前按 manifest.json 核对 19 个交付文件，SHA-256 全部一致，修改本记录后仅 C.md 的哈希会随之变化。`npm run build` 尚未因本地隔离副本缺少 Vue/Vite 依赖而完成；本人上传前仍需在完整仓库执行 `npm run build`，并用管理员和商户账号实际检查网络失败后重试、刷新恢复、状态筛选、分页及他店隔离。
- commit、PR链接及互审人：commit 和 PR 尚未创建，待补填；互审人待小组安排后补填。
- 互审发现与修复复测：互审尚未开始，本节待互审完成后据实记录，不能预填为已通过。
- AI建议的采用、修改、否决与理由：采用“请求发送前保存 clientRequestId + 严格校验恢复字段”的方案；按实际实现将待恢复请求按操作人分别存储，避免不同运营人员互相覆盖；暂不把自动检查写成完整人工验收结果，构建、浏览器流程和互审结果均保留给本人复验后如实补充。

本人本轮主要负责 C 的运营商户工作台前端整合。清算部分在管理员端增加商户与 UTC 截止日期草稿，查看订单明细后再确认入账，并保留原请求以支持失败重试；商户端可查看清算批次和积分账本，通过账户、流水与已确认批次进行对账。兑换券部分先查询状态与明细再核销，并补充筛选与分页；统计和审计部分分别提供平台指标、商户账本和操作记录。本次工作进一步理解了角色权限、状态确认、前端请求幂等和前后端接口配合。

本人贡献比例：本轮主要负责 C 的前端工作台模块，具体百分比待小组依据最终合并和验收记录统一核算。

指导书要求的个人总结与贡献比例基于真实记录另行完成，不复制工具生成的验证记录充当本人实验结果。
