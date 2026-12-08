# 第四轮接口补充

沿用第三轮API与统一 `{code,message,data}`；依赖数据库迁移仍为V1—V7，本轮没有V8，也没有修改历史SQL。

|接口|权限|参数与行为|
|---|---|---|
|GET /api/health|公开|status=UP、iteration=Sprint 4、version=1.0.0；不是深度可用性探针|
|GET /api/admin/reconciliation|ADMIN|同一可重复读快照，citizens/merchants/batches各返回checked、issues、examples，样例最多20条，consistent表示三类异常数均0|
|GET /api/merchant/redemptions/search|MERCHANT|state可选；q为去首尾空白的0—64字符，商品名称按字面包含或券码精确匹配；page>=0，size1—100，默认10；始终限制本商户|
|GET /api/merchant/redemptions/preview|MERCHANT|verifyCode严格UUID形状，接受大写和首尾空白，400格式错，404非本店或不存在|
|POST /api/merchant/redemptions/verify|MERCHANT+CSRF|同上规范化，已核销重复请求返回原状态；取消订单409；最终核销在事务中重新查状态|
|GET已知页面路径和/assets/*|公开静态资源|页面不包含账号业务数据；Vue恢复会话后跳转，业务API仍实施角色校验|

全局对账检查市民账户缺失/余额与流水和、商户余额与流水和及CONFIRMED清算和、批次明细数量与积分和、已确认批次对应流水、批次订单的核销状态/商户/积分归属。它不是财务审计或逐笔任意数据损坏检测器；异常只读提示，不提供自动修复。

CSV由前端从已加载的本人当前页生成，无新后端下载接口；中文带UTF-8 BOM，双引号转义，文本公式保护，负数积分按数值保存。每页最多当前接口默认10条，按钮明确显示“当前页”。

未知API不会回退为Vue HTML。权限不足403、会话缺失401、输入不合规400、资源不存在404、状态冲突409。身份为USER/ADMIN/MERCHANT，运营登录名operator。

参考：[Spring Boot静态内容](https://docs.spring.io/spring-boot/3.5/reference/web/servlet.html)。
