# 第三轮启动、升级与验收

## 1. 放置代码

完整源码包用于整体运行，解压后根目录直接包含backend、frontend、docs、deploy、tests。六个个人包用于向完整第二轮仓库增量提交，操作见docs/team/SPRINT3_GITHUB.md；不要只运行某个人的包。

## 2. 准备数据库

沿用第二轮MySQL。先做数据库备份，再升级；不要drop库，不修改已执行V1—V5文件。Flyway启动时顺序执行V6清算表、V7商户账本表，原用户、行程、积分、商品、订单保留。至少MySQL8.0.16支持CHECK约束，推荐课程现有8.4环境。

新电脑可在deploy中复制 `.env.example` 为 `.env`，设置自己的本地数据库密码，再 `docker compose up -d mysql`；没有Docker可使用已安装MySQL自行建green_travel库及专用用户。`.env`不提交Git。数据库服务先就绪，再启动后端。

## 3. 后端窗口

在项目backend文件夹空白处打开终端，以下每行单独执行（JDK21需已安装并在PATH）：

```powershell
java -version
$env:DB_URL='jdbc:mysql://127.0.0.1:3306/green_travel?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&characterEncoding=UTF-8'
$env:DB_USER='green_travel'
$env:DB_PASSWORD='替换为你的数据库密码'
$env:SEED_DEMO='true'
.\mvnw.cmd spring-boot:run
```

不要关闭该窗口。出现Started GreenTravelApplication后访问http://127.0.0.1:8080/api/health，应显示UP和Sprint3。首次需网络下载Maven依赖；若已有Maven也可用 `mvn spring-boot:run`。演示账号只在SEED_DEMO=true初始化缺失数据，不会覆盖已有密码、余额或库存。

## 4. 前端窗口

另开终端，进入同一项目frontend：

```powershell
node -v
npm ci
npm run dev
```

打开http://127.0.0.1:5173。默认后端8080；若改后端端口，先设置 `$env:API_TARGET='http://127.0.0.1:新端口'` 再启动前端。

账号：citizen/citizen2市民，operator运营，merchant/merchant2商户；首次默认演示密码GreenDemo!2026。仅教学环境启用这些账号。

## 5. 亲手演示第三轮

1. citizen登录，上报一段100km骑行，获得模拟积分；打开出行统计核对汇总。
2. 在积分商城兑换“循环环保袋”，进入我的兑换复制核销码。
3. 退出后merchant登录，订单核销→粘贴券码→查询→核对商品数量→确认核销并发放。
4. operator登录，积分清算→选择青禾低碳生活馆→截止日期选当前UTC日期→生成草稿。
5. 查看批次明细，核对订单、数量和积分；确认入账→二次确认。
6. merchant登录，本店统计核对余额=流水=已确认批次；清算批次查看只属于本店的数据。
7. operator打开平台统计与操作审计；刷新页面应仍保留当前角色会话。merchant2不能查看merchant的批次。

业务只记录模拟积分，没有现金支付/提现。每批最多500笔，有剩余时生成下一批；“没有可清算订单”可能因为未核销、截止日早于核销日或已经归集。

## 6. 测试

后端H2快速测试：backend执行 `.\mvnw.cmd test`。MySQL正式测试先创建独立green_travel_test库，设置 TEST_DB_URL/TEST_DB_USER/TEST_DB_PASSWORD/TEST_DB_DRIVER=com.mysql.cj.jdbc.Driver，再执行同一命令；测试会清理该测试库的业务数据。

前端执行 `npm test`、`npm run build`。仓库根执行 `node tests/verify-sprint3.mjs`。HTTP测试在专用演示库运行：`node tests/sprint3-smoke.mjs --base-url http://127.0.0.1:8080 --output ../sprint3-http-state.json`。脚本创建数据；停止并重启同一后端后，带 `--verify-restart ../sprint3-http-state.json`再次运行。

## 7. 常见错误

- 502：前端代理连不到后端；先看后端窗口启动是否成功，以及8080端口是否对应。
- 数据库连接失败：核对MySQL是否运行、库名/账号/密码/端口，环境变量只对当前终端有效。
- 找不到mvnw：当前目录应是backend，并且隐藏的backend/.mvn/wrapper/maven-wrapper.properties必须齐全。
- 无法重命名jar：Windows正在运行旧jar，先停止自己启动的后端（Ctrl+C），再打包。
- 升级校验和错误：不要改旧迁移，恢复到仓库原文件；不要随意执行Flyway repair掩盖问题。

本轮是第三轮运行版本，第四轮继续最终部署、完整验收与实验材料，不宣称已经完成课程最终版。
