# 核销与搜索设计（E）

券码先strip并按Locale.ROOT转小写，再匹配8-4-4-4-12十六进制格式。preview和verify共用规范化规则，预览不锁住业务；最终verify仍以merchant_id和verify_code重新加锁检查。PENDING→REDEEMED写一次审计；REDEEMED重放直接返回；CANCELLED冲突。大小写和首尾空格不会导致合法券码无法使用。

搜索q为空时保留原分页行为；q最长64字符。条件必须以merchant_id开头，再附可选状态和商品名称LIKE/券码精确条件。LIKE以!为转义符，先转义!再转义%和_，所有值通过占位符绑定。LIKE匹配结果遵循数据库字符集排序规则；不会把用户输入当SQL片段。
