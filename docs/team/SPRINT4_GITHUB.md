# 六人第四轮网页提交方法

只使用网页即可。第三轮A—F已经全部合并，直接从最新main按A→D→E→B→C→F依次提交合并。每个人先阅读本人 docs/members/sprint4/字母.md 和文件清单。

1. 用本人GitHub账号登录 MutsumiLin/git，切回main，确认上一人PR是Merged。点分支下拉，输入本人的第四轮分支名，从main创建。
2. 解压本人ZIP，打开files。用记事本如实填写files/docs/members/sprint4/本人.md，PR说明中的未完成项仍保留未完成，不冒写成功。
3. 仓库网页当前应是本人分支、根目录。点Add file→Upload files，将files里面全部项目目录/根文件拖入；不要拖files这层、外层成员目录或ZIP。这样路径应是backend/src/...，不能是files/backend/...或green-travel-sprint1/backend/...。
4. 对照本人字母-files.txt核对文件数量和路径，含文档、图片、隐藏配置。一次网页上传最多100个文件、每文件25MiB，本次个人包按此范围控制。F若未看到.github或根目录隐藏文件，按本人.md用网页编辑/新建补齐，不能漏传CI。
5. Commit message写清本人本轮修改，直接提交到当前个人分支；不要直接提交main。点击Compare & pull request，base=main、compare=本人分支，填写实际改动和验证后Create pull request。
6. 等检查完成。红叉先看失败步骤，不要以No conflicts当作测试成功；截图或复制错误日志，修复仍提交同一分支，PR自动更新。若个人分支落后main，先将最新main同步到本人分支再检查；有Update branch时选择merge commit；若有冲突，在本人原PR里解决，确认提交目标仍是本人分支，不能直接改main。
7. 组长审查Files changed，确认只含本人清单和真实个人记录；所有检查成功后用Create a merge commit→Merge pull request→Confirm merge。保留分支，不点击Delete branch。下一人回到最新main再建分支。

不要上传node_modules、target、dist、.env、数据库目录、jar或交付ZIP进源码PR。完整源码/可运行版供查阅和部署，可运行jar超过网页单文件限制，不适合当源码上传。

分支与任务见SPRINT4_ROLES.md。网页提交作者取决于登录账号；代传要如实说明，不用改提交作者来伪造个人贡献。

官方说明：[GitHub网页上传](https://docs.github.com/en/repositories/working-with-files/managing-files/adding-a-file-to-a-repository)。
