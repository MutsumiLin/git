# 青行积分系统 · 第三轮迭代

碳中和主题的城市绿色出行积分系统。四轮迭代中的第三轮，在第二轮积分兑换、商品维护与核销基础上增加商户模拟积分清算、统计、对账和操作审计。第四轮再完成最终部署、验收和材料完善。

技术：Vue 3、Spring Boot 3.5、Java 21、Spring JDBC、Flyway、MySQL 8.4。沿用已有依赖，不引入消息中间件。积分事件同步参与数据库事务；减排量与商户清算均为教学模拟，不涉及现金结算。

## 开始使用

1. [第三轮启动与演示](deploy/SPRINT3_RUNBOOK.md)：后端、前端、数据库升级、演示账号及常见错误。
2. [六人固定分工](docs/team/SPRINT3_ROLES.md)：谁负责哪些业务，谁提交哪些文件。
3. [正确提交到 GitHub](docs/team/SPRINT3_GITHUB.md)：先集成第二轮，再依次提交六个第三轮分支。
4. [需求与验收](docs/requirements/SPRINT3.md)、[接口](docs/design/SPRINT3_API.md)、[真实验证记录](docs/testing/SPRINT3_VERIFICATION.md)。

目录根应直接包含 backend、frontend、docs、deploy、tests 和隐藏配置文件。六个增量包必须应用到完整第二轮基线；完整源码包供整体运行和对照。不要把某个人的增量包当成独立软件，也不要用一次上传完整源码的方式替代六人实际协作。

## 快速启动

JDK 21、Node 24（至少 22.18）、MySQL 8.4。数据库连接通过 DB_URL、DB_USER、DB_PASSWORD 设置。首次本地体验启用 SEED_DEMO=true，然后在 backend 执行 `.\mvnw.cmd spring-boot:run`，在另一个 frontend 终端执行 `npm ci`、`npm run dev`，打开 http://127.0.0.1:5173。

默认体验账号 citizen（市民）、operator（运营）、merchant（青禾低碳生活馆），首次演示密码 GreenDemo!2026。已有数据库密码不被初始化器重置。新增 V6、V7 迁移，V1—V5 保持原校验和，不删库升级。

## 验证

后端：`backend` 中 `.\mvnw.cmd test`（H2 快速回归），MySQL 正式验证按部署说明设置 TEST_DB_* 后执行同一命令。前端：`frontend` 中 `npm test`、`npm run build`。仓库根：`node tests/verify-sprint3.mjs`。隔离演示服务：`node tests/sprint3-smoke.mjs --base-url http://127.0.0.1:8080`，此命令会创建演示行程、订单与清算记录。

第三轮各人真实学习、修改、测试、PR 和互审记录填写在 docs/members/sprint3/字母.md。包内提供的自动验证记录不代替个人实际完成记录。历史第二轮文档按原样保存，本轮使用带 SPRINT3 名称的材料。
