# 第三轮：正确提交到 GitHub

对应仓库：MutsumiLin/git。所有第一、二轮分支保留。六人的第三轮代码要分别由本人审查和提交，组长通过PR合并。别在网页上反复上传套着green-travel-sprint1的文件夹。

## 一、这次拿到的文件怎么用

- 00_第二轮集成基线.zip：组长用一次，先把尚未完整合并的第二轮统一起来。含Git bundle、导入脚本、源码对照和历史说明。
- A—F六个第三轮增量包：每人拿自己的包。包里的files/才是要加入仓库的相对路径文件；apply.ps1负责检查并复制，自动带上隐藏配置。
- 第三轮完整源码.zip：供大家整体运行、学习与核对，不由某个人一次性提交以代替团队协作。

不要将个人包中的manifest.json、apply.ps1、files/外壳或压缩包上传仓库。要提交的是files/中的backend、frontend、docs等内容，最终放到仓库根对应路径。

## 二、组长先完成第二轮基线（只做一次）

1. GitHub Desktop打开真正的项目仓库，Repository→Show in Explorer确认位置。应有.git；不是Git安装目录，也不是某个人的代码包。以下用C:\Users\31793\Desktop\git举例，实际路径不同要替换。
2. 点击Fetch origin；有本地未提交修改先保存或commit，别直接覆盖。旧分支不删除。桌面git若仍有之前A补交文件或换行差异，先查看Changes并处理后再导入。
3. 解压00_第二轮集成基线.zip到仓库外，例如桌面“第三轮交付”文件夹，在解压出的00_第二轮集成基线内打开PowerShell。
4. 先预览，再执行导入（每行单独运行）：

```powershell
.\import-baseline.ps1 -Repository 'C:\Users\31793\Desktop\git'
.\import-baseline.ps1 -Repository 'C:\Users\31793\Desktop\git' -Apply
```

如系统阻止本地脚本，先阅读脚本，再仅在当前窗口运行 `Set-ExecutionPolicy -Scope Process Bypass` 后重试。脚本只导入并切换到integration/sprint2-ready，不会替你commit、push、删除分支或强制覆盖。

5. 在GitHub Desktop确认Current branch为integration/sprint2-ready。检查根目录直接有backend/frontend/docs/deploy/tests。History中的原成员作者保留；最上方新增一个明确标为Codex Integration的自动集成提交，它不是六名成员的新个人贡献。
6. 点Publish branch（或Push origin），然后Create Pull Request。网页base选main、compare选integration/sprint2-ready。标题“chore: 整合第二轮目录与缺失配置”。查看Files changed：重复外壳目录被规范化，隐藏配置和第二轮代码齐全。此PR主要做基线整合。
7. 核对后选择Create a merge commit并确认；保留分支。若显示冲突或main后来新增了提交，先审查差异正常合并，不用Force push、reset --hard覆盖成员代码。
8. 回Desktop切main→Fetch origin→Pull origin。此时才开始第三轮。完整六包集成前不是第三轮可发布版本。

命令行导入等价步骤（仅在已有干净仓库根执行，替换bundle路径）：

```powershell
git bundle verify 'C:\解压位置\00_第二轮集成基线\sprint2-baseline.bundle'
git fetch 'C:\解压位置\00_第二轮集成基线\sprint2-baseline.bundle' 'refs/heads/integration/sprint2-ready:refs/heads/integration/sprint2-ready'
git switch integration/sprint2-ready
git push -u origin integration/sprint2-ready
```

## 三、六人依次提交第三轮

推荐A→E→D→B→C→F。后一位等前一位PR合并，先更新main再建新分支。成员可以提前用完整源码包学习和运行，但正式提交只复制本人文件。

|成员|分支名|commit建议|
|---|---|---|
|A|feat/sprint3-a-platform|feat(platform): add audit browsing and restore all role sessions|
|E|feat/sprint3-e-settlement|feat(settlement): batch and confirm redeemed orders|
|D|feat/sprint3-d-statistics|feat(points): add merchant ledger and role statistics|
|B|feat/sprint3-b-statistics|feat(citizen): add trip statistics and reconciliation view|
|C|feat/sprint3-c-workspace|feat(workspace): add settlement verification and reports|
|F|test/sprint3-f-verification|test(sprint3): verify settlement consistency and deployment|

以A为例，其他人替换字母、分支和commit文字：

1. 本人电脑clone该仓库（已有本地仓库则直接用），Desktop中先切main，Fetch/Pull。
2. Branch→New branch，输入feat/sprint3-a-platform，基于最新main创建。不要从自己旧的第一轮分支继续提交第三轮。
3. 解压A包到仓库外，在A包内PowerShell先预览再应用：

```powershell
.\apply.ps1 -Repository 'C:\Users\31793\Desktop\git'
.\apply.ps1 -Repository 'C:\Users\31793\Desktop\git' -Apply
```

脚本校验分支、第二轮基线祖先、原文件内容与包内哈希。检测到本地不同版本会停止，不自动覆盖。不要跳过报错把整个完整源码包盖上去。

4. 回到项目仓库，阅读docs/members/sprint3/A.md及其清单，运行检查并填写本人真实记录。文档也要commit，包括UML源文件、任务记录和验证说明；不要提交node_modules、target、dist、.env、真实密码和数据库文件。
5. 设置本人身份（只在本项目生效；邮箱使用自己GitHub账号验证过的邮箱或个人noreply邮箱）：

```powershell
git config user.name '自己的GitHub显示名'
git config user.email '自己的GitHub邮箱'
git config --get user.name
git config --get user.email
```

6. 在仓库根只暂存自己的文件清单，审查后再commit：

```powershell
git add --pathspec-from-file=docs/members/sprint3/A-files.txt
git diff --cached --stat
git diff --cached
git commit -m 'feat(platform): add audit browsing and restore all role sessions'
git log -1 --format=fuller
git push -u origin feat/sprint3-a-platform
```

GitHub Desktop方式：Changes只勾选自己的文件，Summary填上述commit说明，点击Commit to当前分支，再Publish branch/Push origin。History点最新commit核对Author是本人。不要替其他五人配置身份或代做commit。

7. Create Pull Request，base=main，compare=本人第三轮分支。标题与本次业务一致；正文参考docs/members/sprint3/A-PR.md，写自己实际改动和真实验证，尚未做的保留“待完成”。
8. 指定互审成员检查Files changed，测试可在完整版本中复验。组长选择Create a merge commit，不选择会合并成单一作者记录的squash方式；不删分支、不改原commit作者。合并后下一位从更新后的main开始。

## 四、正确理解“是谁的分支”

分支只是提交的指针，不属于某一个人的代码所有权。页面Updated头像常反映最近活动；重命名或组长推送不会自动改掉旧commit的Author。课程协作以真实个人commit、PR、互审和实际修改为证据。推送者、作者和合并者可以不同。

## 五、组长最终检查

六个PR都合并后，更新main，运行backend测试、frontend测试与构建及 `node tests/verify-sprint3.mjs`；按部署手册演示完整流程。核对提交清单、隐藏配置和各成员记录。只将全部六包整合后的第三轮称作本轮交付，第四轮再做课程最终版。

如果别人没有提交完，不代替他们伪造commit；让本人继续完成本领域修改、验证和PR。遇到“没有权限”检查协作者权限与本人登录账号；遇到登录问题用Desktop正常认证，不共享账号或token。
