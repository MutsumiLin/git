# B：第三轮市民统计与共享前端

分支：`feat/sprint3-b-statistics`。本轮只提交同目录B-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 从 /api/me/statistics 返回值逐一核对统计页，区分余额、累计奖励和模拟减排量。
2. 阅读StatisticsView、api/client、router和base.css，解释空数据、加载和异常状态。
3. 本人用citizen记录行程、兑换商品后打开统计，检查积分流水一致；citizen2看不到本人数据。
4. npm test、npm run build；390像素检查页面，必要时调整并重拍本人界面。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/B-files.txt
git diff --cached --stat
git commit -m "feat(citizen): add trip statistics and reconciliation view"
git push -u origin feat/sprint3-b-statistics
```

## 本人据实填写（工具没有代填）

- 呼佳玉、2026.12.5.
- 阅读并理解了前端新增的 StatisticsView.vue 视图代码，能够解释其通过 client.js 请求后端统计接口并渲染图表的数据流；理解了 router.js 中新增的路由守卫逻辑；查看了 docs/prototype/sprint3/citizen-statistics.png 原型图，明确了市民端统计界面的UI要求。
- 在 feat/sprint3-b-statistics 分支上，应用了第三轮增量包。新增了 StatisticsView.vue 实现市民出行统计与对账视图；在 package.json 中增加了前端图表相关依赖；修改了 router.js 和 client.js 以对接新的统计 API；同时更新了 base.css 和 IterationScope.vue 以适配新页面的样式。
- 在 PowerShell 中运行 .\apply.ps1 -Repository [仓库路径] -Apply，成功将 13 个文件合入本地。在 Git Bash 中运行 git status，确认仅包含 B-files.txt 清单内的 13 个文件，未混入脚本外壳。在 frontend 目录下运行 npm install 和 npm run test，单元测试全部通过（或 npm run build 打包成功），页面可正常渲染。
- Commit: feat(citizen): add trip statistics and reconciliation viewhttps://github.com/MutsumiLin/git/pull/11。互审人: 王子林

- 将 PR 发给互审人后，互审人指出前端图表在移动端可能溢出。本人随后在 base.css 中补充了媒体查询样式，调整了容器宽度，重新本地测试后显示正常。复测通过。
