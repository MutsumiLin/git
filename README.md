# 青行积分系统 1.0.0 最终版

碳中和主题的城市绿色出行积分系统。Vue3、Spring Boot3、Spring JDBC、Flyway、Java21、MySQL8.4；四轮迭代完成教学模拟软件。第四轮新增全局对账、本店订单搜索、券码规范化、当前页CSV导出和使用指南，并把前端打入可执行jar。前端和后端可在同一端口运行。

## 先做什么

1. 协作提交：先读 [第四轮先读](第四轮先读.md) 和 [六人网页提交方法](docs/team/SPRINT4_GITHUB.md)。第三轮A—F现已全部合入main，已按提交35a00d9核对；直接从最新main开始第四轮，不再补交第三轮文件。
2. 直接演示：使用交付中的“第四轮_可运行最终版.zip”，先安装Java21，解压后运行“启动演示.cmd”，访问 http://127.0.0.1:8080 。该快捷演示使用本地持久化H2；正式课程MySQL验证另见测试记录。
3. 从源码构建：Node22.18+或24、Java21，在项目根目录 PowerShell 执行 `powershell -NoProfile -ExecutionPolicy Bypass -File deploy/build-final.ps1`；然后运行 `powershell -NoProfile -ExecutionPolicy Bypass -File deploy/run-demo.ps1`。首次构建需要联网下载依赖。
4. 使用MySQL运行：见 [最终部署手册](deploy/FINAL_RUNBOOK.md)，保留数据升级时不要删除数据库或修改V1—V7迁移。

演示账号 citizen / citizen2，运营 operator，商户 merchant / merchant2；显式启用演示数据时初始密码 GreenDemo!2026。历史账号不会在重启时重置密码。演示包不包含Java、Node或MySQL安装器。

## 完整业务

市民上报公交、地铁、骑行 → 按当时规则计算模拟减排与奖励 → 积分商城兑换扣分和减库存 → 待核销可取消退款 → 商户查询确认核销 → 运营按商户及UTC截止日生成清算批次 → 确认后商户积分入账 → 市民、商户、平台统计与全局对账 → 操作审计。

核心边界：账号角色与商户隔离；请求编号幂等；并发防超扣超卖；价格快照；同事务事件入账和失败回滚；批次订单唯一归集；历史规则不重算。全局对账报告异常，不修改历史账本。CSV只导出当前页，无后台全量导出。

## 文档与分工

- [最终需求与课程对应](docs/requirements/FINAL_TRACEABILITY.md)、[最终接口](docs/design/FINAL_API.md)、[模型](docs/models/sprint4/README.md)。
- [用户手册](docs/USER_MANUAL.md)、[验收脚本](docs/testing/FINAL_ACCEPTANCE.md)、[真实验证](docs/testing/SPRINT4_VERIFICATION.md)。
- A工程权限，B市民前端，C后台前端，D积分后端，E商品订单清算后端，F测试部署。个人增量清单在 docs/members/sprint4/，历史成员记录保留。
- [AI使用记录](docs/AI_USAGE_SPRINT4.md)说明自动化生成和检查范围；成员须自己阅读、验证、修改、填写个人记录与课程报告，不能把自动记录当作自己的测试经历。

本系统不连接真实交通平台，不签发碳证、不办理现金清算。最终软件交付并不等同于已代替学生完成所有实验报告、个人总结和教师验收。
