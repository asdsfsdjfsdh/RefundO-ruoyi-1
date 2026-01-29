# 国际化快速查找表

## 按使用场景分类

### 1. Controller层 - 导出功能

| 原硬编码文本 | 国际化键 | 方法调用 |
|------------|---------|----------|
| "用户数据" | export.user.data | MessageUtils.message("export.user.data") |
| "岗位数据" | export.post.data | MessageUtils.message("export.post.data") |
| "操作日志" | export.operlog.data | MessageUtils.message("export.operlog.data") |
| "登录日志" | export.logininfor.data | MessageUtils.message("export.logininfor.data") |

**使用示例:**
```java
util.exportExcel(response, list, MessageUtils.message("export.user.data"));
```

### 2. Controller层 - 错误消息

| 原硬编码文本 | 国际化键 | 方法调用 |
|------------|---------|----------|
| "用户不存在" | prompt.user.notexist | MessageUtils.message("prompt.user.notexist") |
| "下载文件失败" | prompt.file.download.error | MessageUtils.message("prompt.file.download.error") |

**使用示例:**
```java
return AjaxResult.error(MessageUtils.message("prompt.user.notexist"));
```

### 3. Controller层 - 带参数消息

| 场景 | 国际化键 | 参数 | 方法调用 |
|------|---------|------|----------|
| 密码错误次数 | user.password.retry.limit.count | {次数} | MessageUtils.message("user.password.retry.limit.count", count) |
| 账户锁定 | user.password.retry.limit.exceed | {次数}, {分钟} | MessageUtils.message("user.password.retry.limit.exceed", count, minutes) |

**使用示例:**
```java
String msg = MessageUtils.message("user.password.retry.limit.count", 5);
// 输出: "密码输入错误5次" / "Incorrect password entered 5 time(s)"
```

### 4. Monitor层 - 缓存名称

| 原硬编码文本 | 国际化键 | 方法调用 |
|------------|---------|----------|
| "用户信息" | cache.login_token | MessageUtils.message("cache.login_token") |
| "配置信息" | cache.sys_config | MessageUtils.message("cache.sys_config") |
| "数据字典" | cache.sys_dict | MessageUtils.message("cache.sys_dict") |
| "验证码" | cache.captcha_code | MessageUtils.message("cache.captcha_code") |
| "防重提交" | cache.repeat_submit | MessageUtils.message("cache.repeat_submit") |
| "限流处理" | cache.rate_limit | MessageUtils.message("cache.rate_limit") |
| "密码错误次数" | cache.pwd_err_cnt | MessageUtils.message("cache.pwd_err_cnt") |

**使用示例:**
```java
caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY,
    MessageUtils.message("cache.login_token")));
```

### 5. 日志记录 - 日志消息

| 场景 | 国际化键 | 使用建议 |
|------|---------|---------|
| 文件下载错误 | prompt.file.download.error | log.error(MessageUtils.message("prompt.file.download.error"), e) |

**使用示例:**
```java
log.error(MessageUtils.message("prompt.file.download.error"), e);
```

---

## 按模块分类

### 用户管理 (module.user)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 导出文件名 | export.user.data | 用户数据 | User Data |

### 角色管理 (module.role)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.role | 角色管理 | Role Management |

### 部门管理 (module.dept)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.dept | 部门管理 | Department Management |

### 菜单管理 (module.menu)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.menu | 菜单管理 | Menu Management |

### 岗位管理 (module.post)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.post | 岗位管理 | Post Management |
| 导出文件名 | export.post.data | 岗位数据 | Post Data |

### 字典管理 (module.dict)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.dict | 字典管理 | Dictionary Management |
| 字典类型 | module.dict.type | 字典类型 | Dictionary Type |
| 字典数据 | module.dict.data | 字典数据 | Dictionary Data |

### 参数配置 (module.config)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.config | 参数管理 | Parameter Management |

### 通知公告 (module.notice)

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 模块名称 | module.notice | 通知公告 | Notice Announcement |

### 监控模块

| 类型 | 国际化键 | 中文 | English |
|------|---------|------|---------|
| 操作日志 | module.operlog | 操作日志 | Operation Log |
| 登录日志 | module.logininfor | 登录日志 | Login Log |
| 在线用户 | module.online | 在线用户 | Online User |
| 系统监控 | module.monitor | 系统监控 | System Monitor |
| 缓存监控 | module.cache | 缓存监控 | Cache Monitor |

---

## 完整键名列表（A-Z）

### C - cache.*
- cache.captcha_code - 验证码
- cache.login_token - 用户信息
- cache.pwd_err_cnt - 密码错误次数
- cache.rate_limit - 限流处理
- cache.repeat_submit - 防重提交
- cache.sys_config - 配置信息
- cache.sys_dict - 数据字典

### E - export.*
- export.logininfor.data - 登录日志
- export.operlog.data - 操作日志
- export.post.data - 岗位数据
- export.user.data - 用户数据

### M - module.*
- module.cache - 缓存监控
- module.config - 参数管理
- module.dept - 部门管理
- module.dict - 字典管理
- module.dict.data - 字典数据
- module.dict.type - 字典类型
- module.job - 定时任务
- module.logininfor - 登录日志
- module.menu - 菜单管理
- module.monitor - 系统监控
- module.notice - 通知公告
- module.offline - 在线用户
- module.operlog - 操作日志
- module.post - 岗位管理
- module.role - 角色管理
- module.user - 用户管理

### O - operation.*
- operation.clean - 清空数据
- operation.delete - 删除
- operation.export - 导出
- operation.force - 强制退出
- operation.grant - 授权
- operation.import - 导入
- operation.insert - 新增
- operation.query - 查询
- operation.unlock - 账户解锁
- operation.update - 修改

### P - prompt.*
- prompt.file.download.error - 下载文件失败
- prompt.upload.exceed.maxsize - 上传文件大小超出限制
- prompt.upload.filename.exceed.length - 上传文件名过长
- prompt.user.notexist - 用户不存在

### S - swagger.*
- swagger.field.mobile - 用户手机
- swagger.field.password - 用户密码
- swagger.field.username - 用户名称
- swagger.field.user.entity - 用户实体

---

## 使用模式速查

### 模式1: 获取简单消息
```java
String message = MessageUtils.message("module.user");
```

### 模式2: 获取带参数的消息
```java
String message = MessageUtils.message("user.password.retry.limit.count", 5);
```

### 模式3: 获取模块标题
```java
String title = MessageUtils.getModuleTitle("user");  // "用户管理"
```

### 模式4: 获取完整操作标题
```java
String title = MessageUtils.getOperationTitle("user", "export");  // "用户管理 - 导出"
```

---

## 搜索替换正则表达式

### IDEA/Eclipse 搜索替换

**查找导出文件名:**
```
查找: util\.exportExcel\([^,]+,\s*[^,]+,\s*"用户数据"\)
替换: util.exportExcel(response, list, MessageUtils.message("export.user.data"))
```

**查找错误消息:**
```
查找: AjaxResult\.error\("用户不存在"\)
替换: AjaxResult.error(MessageUtils.message("prompt.user.notexist"))
```

**查找缓存名称:**
```
查找: new SysCache\([^,]+,\s*"用户信息"\)
替换: new SysCache(CacheConstants.LOGIN_TOKEN_KEY, MessageUtils.message("cache.login_token"))
```

---

## 测试方法

### 1. 测试中文环境
```java
// 设置请求头 Accept-Language: zh-CN
// 或在浏览器中设置为中文
```

### 2. 测试英文环境
```java
// 设置请求头 Accept-Language: en-US
// 或在浏览器中设置为英文
```

### 3. 验证国际化键是否存在
```java
try {
    String message = MessageUtils.message("export.user.data");
    System.out.println("中文: " + message);
} catch (Exception e) {
    System.err.println("国际化键不存在或配置错误");
}
```

---

## 常见问题

### Q1: 为什么国际化键找不到？
**A:** 确保 messages_zh.properties 和 messages_en.properties 中都有该键的定义

### Q2: 参数顺序如何确定？
**A:** 查看messages文件中的定义，{0}对应第一个参数，{1}对应第二个参数，以此类推

### Q3: 如何添加新的国际化键？
**A:**
1. 在 messages_zh.properties 中添加: key=中文值
2. 在 messages_en.properties 中添加: key=English value
3. 使用: MessageUtils.message("key")

### Q4: 特殊字符如何处理？
**A:**
- 单引号使用两个单引号转义: ''
- 换行使用 \n
- 其他特殊字符参考Java properties文件规范
