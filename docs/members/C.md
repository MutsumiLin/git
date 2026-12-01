# 成员 C 第一轮代码说明

主责：公共布局与运营商户端。姓名由组内替换，当前分工编号不代表已经完成了本人审查。

## 本包内容

公共 AppShell、图标、运营与商户工作台、当前规则及真实商品只读视图、迭代范围提示。

代码入口：frontend/src/components/AppShell.vue、GreenIcon.vue、IterationScope.vue；views/WorkspaceView.vue；api/workspace.js。

完整文件列表见 `C-files.txt`。这是一份项目增量，需与其他五包按相同目录集成。

## 按顺序学习和操作

1. 与 B 统一布局、基础变量和登录态，不另建一套身份系统。
2. 阅读 AppShell，核对市民、运营和商户菜单的区分。
3. 接 E 的两个后台商品接口和 D 的规则查询，保证没有固定的虚构统计。
4. 用 operator 查看四个商品，用 merchant 查看本店三个商品，比较商户归属。
5. 检查每个后续迭代入口的真实范围说明，保存截图并补人工验收。

## 验证与交接

完整 frontend 中 npm run build；分别以 operator 和 merchant 登录 /workspace，核对真实数据范围。

B 共用组件和样式；A 提供角色；D 提供规则；E 提供商品范围查询；F 汇总浏览器验证。

## 建议提交

在仓库根目录完成自己的修改和检查后：

```powershell
git add --pathspec-from-file=docs/members/C-files.txt
git diff --cached --stat
git commit -m "feat(workspace): add shared layout and role workbenches"
```

提交与推送前先按 docs/team/GITHUB_COMMIT_GUIDE.md 同步仓库。使用自己的身份，不把别人的文件一并暂存。

## 人工验收与 AI 使用记录

本包由 Codex 辅助生成并完成整套集成基线验证。下面内容由成员实际执行后填写：

- 实际姓名和日期：待填。
- 已阅读并能解释的代码：待填。
- 人工修改、原因与对应提交：待填。
- 本人运行的测试、实际结果及证据：待填。
- 互审人、问题与修复：待填。
- AI 建议中采用、修改、否决的内容及理由：待填。

课程个人总结二百至四百字，基于实际任务与收获撰写；不直接把这份说明当已完成的个人总结。
