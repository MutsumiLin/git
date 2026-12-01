# A：第三轮工程权限、审计与集成

分支：`feat/sprint3-a-platform`。本轮只提交同目录A-files.txt列出的文件；六包整合成同一个项目。

## 一步一步完成

1. 阅读SecurityConfig，给 /api/me 增加精确authenticated规则，解释为什么不能放开整个 /api/me/**。
2. 跟踪AuditController的分页与角色边界，检查审计数据中的操作人。
3. 亲自运行AuthFlowTest；三类账号分别登录、刷新，核对身份恢复。
4. 组织第二轮集成基线审查与本轮接口评审，只用一条真实集成记录协调，不替五人制造提交。

## 正确提交

先按 docs/team/SPRINT3_GITHUB.md 完成第二轮基线与分支准备，再应用自己的包，审查和验证。共享后端新增测试由F统一提交，D/E可以提前在完整源码包中运行，避免交叉修改同一测试支撑文件。

```powershell
git add --pathspec-from-file=docs/members/sprint3/A-files.txt
git diff --cached --stat
git commit -m "feat(platform): add audit browsing and restore all role sessions"
git push -u origin feat/sprint3-a-platform
```

## 本人据实填写

- 姓名、日期：王子林 12.1
- 阅读并能解释的代码/图：
- 本人实际修改、原因：
- 实际运行命令、结果与证据：
- commit、PR链接及互审人：
- 互审发现与修复复测：
- AI建议的采用、修改、否决与理由：

