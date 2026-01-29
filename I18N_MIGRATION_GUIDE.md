# 后台管理国际化完善指南

## 已添加的国际化资源

### 1. 模块标题 (用于@Log注解)

| 键名 | 中文 | English |
|------|------|---------|
| module.user | 用户管理 | User Management |
| module.role | 角色管理 | Role Management |
| module.dept | 部门管理 | Department Management |
| module.menu | 菜单管理 | Menu Management |
| module.post | 岗位管理 | Post Management |
| module.dict | 字典管理 | Dictionary Management |
| module.dict.type | 字典类型 | Dictionary Type |
| module.dict.data | 字典数据 | Dictionary Data |
| module.config | 参数管理 | Parameter Management |
| module.notice | 通知公告 | Notice Announcement |
| module.operlog | 操作日志 | Operation Log |
| module.logininfor | 登录日志 | Login Log |
| module.online | 在线用户 | Online User |
| module.job | 定时任务 | Scheduled Job |
| module.monitor | 系统监控 | System Monitor |
| module.cache | 缓存监控 | Cache Monitor |

### 2. 操作类型

| 键名 | 中文 | English |
|------|------|---------|
| operation.export | 导出 | Export |
| operation.import | 导入 | Import |
| operation.insert | 新增 | Insert |
| operation.update | 修改 | Update |
| operation.delete | 删除 | Delete |
| operation.query | 查询 | Query |
| operation.grant | 授权 | Grant |
| operation.force | 强制退出 | Force Logout |
| operation.clean | 清空数据 | Clean Data |
| operation.unlock | 账户解锁 | Unlock Account |

### 3. 缓存名称

| 键名 | 中文 | English |
|------|------|---------|
| cache.login_token | 用户信息 | User Information |
| cache.sys_config | 配置信息 | Configuration Information |
| cache.sys_dict | 数据字典 | Data Dictionary |
| cache.captcha_code | 验证码 | Captcha Code |
| cache.repeat_submit | 防重提交 | Repeat Submit Prevention |
| cache.rate_limit | 限流处理 | Rate Limiting |
| cache.pwd_err_cnt | 密码错误次数 | Password Error Count |

### 4. 导出文件名

| 键名 | 中文 | English |
|------|------|---------|
| export.user.data | 用户数据 | User Data |
| export.post.data | 岗位数据 | Post Data |
| export.operlog.data | 操作日志 | Operation Log |
| export.logininfor.data | 登录日志 | Login Log |

### 5. 常用提示消息

| 键名 | 中文 | English |
|------|------|---------|
| prompt.user.notexist | 用户不存在 | User does not exist |
| prompt.file.download.error | 下载文件失败 | File download error |
| prompt.upload.exceed.maxsize | 上传文件大小超出限制 | Uploaded file size exceeds limit |
| prompt.upload.filename.exceed.length | 上传文件名过长 | Uploaded file name too long |

### 6. API接口描述 (用于Swagger)

| 键名 | 中文 | English |
|------|------|---------|
| api.user.list | 获取用户列表 | Get user list |
| api.user.info | 获取用户详细 | Get user details |
| api.user.add | 新增用户 | Add user |
| api.user.edit | 更新用户 | Update user |
| api.user.delete | 删除用户信息 | Delete user |
| api.user.entity | 用户实体 | User entity |

### 7. Swagger字段描述

| 键名 | 中文 | English |
|------|------|---------|
| swagger.field.username | 用户名称 | Username |
| swagger.field.password | 用户密码 | User Password |
| swagger.field.mobile | 用户手机 | User Mobile |

---

## 使用方法

### 方法1: 使用MessageUtils工具类

```java
import com.refund.common.utils.MessageUtils;

// 示例1: 获取简单消息
String title = MessageUtils.message("module.user"); // 中文: "用户管理", English: "User Management"

// 示例2: 获取带参数的消息
String errorMsg = MessageUtils.message("user.password.retry.limit.count", 5); // "密码输入错误5次"

// 示例3: 获取模块标题
String userModule = MessageUtils.getModuleTitle("user"); // "用户管理"

// 示例4: 获取完整操作标题
String exportTitle = MessageUtils.getOperationTitle("user", "export"); // "用户管理 - 导出"
```

### 方法2: 在Controller中使用@Log注解

**之前（硬编码）:**
```java
@Log(title = "用户管理", businessType = BusinessType.EXPORT)
public void export(HttpServletResponse response) {
    // ...
}
```

**之后（国际化）:**
```java
@Log(title = "#{@messageUtils.message('module.user')}", businessType = BusinessType.EXPORT)
public void export(HttpServletResponse response) {
    // ...
}
```

或者更简单的方式：
```java
@Log(title = "用户管理", businessType = BusinessType.EXPORT) // 保持不变，@Log注解的title可以不国际化
public void export(HttpServletResponse response) {
    String fileName = MessageUtils.message("export.user.data"); // 只国际化动态内容
    // ...
}
```

### 方法3: 在Controller中返回消息

**之前（硬编码）:**
```java
return AjaxResult.error("用户不存在");
```

**之后（国际化）:**
```java
return AjaxResult.error(MessageUtils.message("prompt.user.notexist"));
```

### 方法4: 导出文件名

**之前（硬编码）:**
```java
util.exportExcel(response, list, "用户数据");
```

**之后（国际化）:**
```java
util.exportExcel(response, list, MessageUtils.message("export.user.data"));
```

### 方法5: Swagger注解

**之前（硬编码）:**
```java
@ApiOperation("获取用户列表")
@ApiImplicitParam(name = "username", value = "用户名称", dataType = "String")
```

**之后（国际化）:**
```java
@ApiOperation("#{@messageUtils.message('api.user.list')}")
@ApiImplicitParam(name = "username", value = "#{@messageUtils.message('swagger.field.username')}", dataType = "String")
```

**注意:** Swagger注解中使用SpEL表达式可能在某些版本不支持，可以保持硬编码或使用常量类。

### 方法6: 缓存名称

**之前（硬编码）:**
```java
caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, "用户信息"));
```

**之后（国际化）:**
```java
caches.add(new SysCache(CacheConstants.LOGIN_TOKEN_KEY, MessageUtils.message("cache.login_token")));
```

---

## 替换优先级建议

### P0 - 高优先级 (用户可见的文本)

1. **错误消息** - 所有 `AjaxResult.error()` 和 `R.fail()` 中的中文
2. **成功消息** - 所有 `AjaxResult.success()` 中的中文
3. **导出文件名** - Excel导出时的文件名
4. **提示消息** - 给用户看的提示信息

### P1 - 中优先级 (间接用户可见)

1. **@Log注解title** - 审计日志中的操作标题
2. **缓存名称** - 缓存监控页面显示的名称
3. **API文档** - Swagger注解中的描述

### P2 - 低优先级 (主要用于开发调试)

1. **日志消息** - logger.info/debug中的描述性文本
2. **注释** - 代码注释中的中文说明

---

## 批量替换示例

### 替换用户管理Controller中的导出文件名

**查找:**
```java
util.exportExcel(response, list, "用户数据");
```

**替换为:**
```java
util.exportExcel(response, list, MessageUtils.message("export.user.data"));
```

### 替换错误消息

**查找:**
```java
return AjaxResult.error("用户不存在");
```

**替换为:**
```java
return AjaxResult.error(MessageUtils.message("prompt.user.notexist"));
```

### 替换缓存名称

**查找:**
```java
caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, "配置信息"));
```

**替换为:**
```java
caches.add(new SysCache(CacheConstants.SYS_CONFIG_KEY, MessageUtils.message("cache.sys_config")));
```

---

## 注意事项

1. **@Log注解的title**: 可以保持中文，因为这只是系统内部日志，不影响最终用户
2. **Swagger注解**: 使用SpEL表达式时需要确认版本兼容性
3. **常量类**: 可以创建常量类存放常用的消息键
4. **性能**: MessageUtils使用了缓存，性能影响很小
5. **测试**: 替换后需要测试中英文切换功能

---

## 快速参考

### 常用消息键速查表

```java
// 模块
"module.user"              -> 用户管理
"module.role"              -> 角色管理
"module.dept"              -> 部门管理
"module.menu"              -> 菜单管理

// 操作
"operation.export"         -> 导出
"operation.import"         -> 导入
"operation.insert"         -> 新增
"operation.update"         -> 修改
"operation.delete"         -> 删除

// 文件名
"export.user.data"         -> 用户数据
"export.post.data"         -> 岗位数据
"export.operlog.data"      -> 操作日志

// 缓存
"cache.login_token"        -> 用户信息
"cache.sys_config"         -> 配置信息
"cache.sys_dict"           -> 数据字典

// 提示
"prompt.user.notexist"     -> 用户不存在
"prompt.file.download.error" -> 下载文件失败
```

---

## 完成状态

- ✅ 添加模块标题国际化键
- ✅ 添加操作类型国际化键
- ✅ 添加缓存名称国际化键
- ✅ 添加导出文件名国际化键
- ✅ 添加常用提示国际化键
- ✅ 添加API接口描述国际化键
- ✅ 添加Swagger字段描述国际化键
- ✅ 创建MessageUtils工具类
- ✅ 编写使用指南和示例

下一步：根据此指南逐步替换代码中的硬编码文本。
