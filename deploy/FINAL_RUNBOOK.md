# 最终部署与运行（F）

## 方式一：直接演示
解压“第四轮_可运行最终版.zip”，安装Java21并使java在PATH内，双击“启动演示.cmd”。程序运行后访问 http://127.0.0.1:8080 ，控制台Ctrl+C停止，关闭后数据仍在程序目录 .data。也可PowerShell `powershell -NoProfile -ExecutionPolicy Bypass -File deploy/run-demo.ps1 -Port 8081` 换端口。Windows下载安全提示应自行核实文件来源。

这条便捷路径用H2文件数据库，适合无MySQL的个人演示；正式MySQL测试已另行实施。不要同时从两个进程打开同一个H2文件；不要删除.data来“修复”数据库。升级前复制整个.data作为备份，停止进程后替换jar。

## 方式二：源码构建并使用MySQL
1. Java21、Node22.18+或24、MySQL8.4可用。进入完整项目根目录，不进入Git安装目录。
2. 创建UTF8MB4数据库green_travel和专用账号green_travel，账号只授权该库。不要把root空口令带到课程部署环境；本次工具的临时独立测试库不作为部署范例。
3. 设置PowerShell环境变量：
```powershell
$env:DB_URL='jdbc:mysql://127.0.0.1:3306/green_travel?connectionTimeZone=UTC&forceConnectionTimeZoneToSession=true&characterEncoding=UTF-8'
$env:DB_USER='green_travel'
$env:DB_PASSWORD='填写你自己的数据库密码'
$env:SEED_DEMO='true'
$env:DEMO_PASSWORD='填写本组演示密码'
powershell -NoProfile -ExecutionPolicy Bypass -File deploy/build-final.ps1
java -jar backend/target/green-travel-1.0.0.jar
```
构建先跑前端和H2测试，再将frontend/dist复制到backend/target/classes/static，打包可执行jar。单独`mvn package`不包含Vue页面，请使用最终构建脚本。测试连接由TEST_DB_*控制，与DB_*独立；测试会清理业务表，MySQL测试库名称必须以_test结尾。

## 方式三：可选Docker配置
本环境未安装Docker，以下配置未实机启动验证，不计入已完成部署证据。复制deploy/.env.example为deploy/.env，填写DB_PASSWORD、MYSQL_ROOT_PASSWORD并按需SEED_DEMO=true，然后在deploy执行：
```powershell
docker compose --env-file .env -f compose.final.yml up --build -d
docker compose --env-file .env -f compose.final.yml logs -f app
```
Node构建前端，JDK构建后端，最终JRE镜像非root运行。只暴露本机8080，MySQL使用独立卷。不要使用`down -v`删除数据。镜像可用性及本地网络需部署者确认。[多阶段构建参考](https://docs.docker.com/build/building/multi-stage/)。

## 第三轮升级、备份与回退
本轮没有新迁移，Flyway仍停在V7。先停止旧服务、用mysqldump备份数据库，保留旧jar和部署变量，然后替换最终jar。启动应校验V1—V7，保留订单、库存、余额和清算。旧服务未停止前不要让两版同时使用同一演示库。回退时停止新版再换旧jar；如有数据库人工修复，应按备份方案处理，不能用改旧SQL方式绕过校验。

## 部署后验收
/api/health显示1.0.0；/login和直接刷新/workspace、/wallet可打开；账号登录后业务流程完整；匿名/api/me为401；市民不能访问运营对账；重启前后余额和订单不变；先备份再交付。最终CI为Final verification，组员PR需等绿灯，无冲突只表示Git能合并，不表示测试通过。
