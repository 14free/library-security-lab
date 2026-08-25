# 图书管理系统安全审计报告

> **⚠️ 免责声明：本项目仅用于安全学习与教育目的，严禁用于非法用途。**

---

## 一、项目概述

### 1.1 项目背景
本项目是基于 SpringBoot + Vue 的图书管理系统，实现了图书查询、借阅管理、用户登录注册等核心功能。为深入学习 Web 安全，项目主动植入了 4 类常见 Web 漏洞，并提供完整的漏洞复现、代码审计与安全修复方案。

### 1.2 技术栈
| 层级 | 技术 |
|-----|------|
| 后端框架 | Spring Boot 2.7 |
| ORM | MyBatis + tk.mybatis |
| 数据库 | MySQL 8.0 |
| 前端框架 | Vue 2.6 |
| UI 组件 | Element UI |
| 辅助工具 | Burp Suite |

---

## 二、漏洞清单总览

| 序号 | 漏洞类型 | 危险等级 | 所在位置 | 状态 |
|-----|---------|---------|---------|------|
| 1 | SQL 注入 | 🔴 高危 | `BookMapper.java` | 已修复 |
| 2 | 水平越权 (IDOR) | 🔴 高危 | `BorrowRecordController.java` | 已修复 |
| 3 | 敏感信息泄露 | 🟡 中危 | `UserController.java` | 已修复 |
| 4 | 任意文件上传 | 🔴 高危 | `FileController.java` | 已修复 |

---

## 三、漏洞详情

### 3.1 SQL 注入（图书搜索接口）

#### 漏洞原理
MyBatis 中 `${}` 是字符串直接拼接，不会做预编译。用户输入的恶意 SQL 片段会被直接拼接到查询语句中执行。而 `#{}` 是预编译参数占位符，参数会被当作纯文本处理，无法篡改 SQL 逻辑。

#### 漏洞代码
```java
// BookMapper.java
@Select("SELECT * FROM books WHERE book_name LIKE '%${bookName}%' AND author LIKE '%${author}%'")
List<Book> searchBooksVuln(@Param("bookName") String bookName, @Param("author") String author);
```

#### 复现步骤（Burp Suite）
1. 正常访问图书搜索接口，Burp 抓包
2. 修改 `bookName` 参数为：`' OR '1'='1' -- -`
3. 验证：返回所有图书，说明条件被永真化
4. UNION 注入流程：
    - `ORDER BY 5 -- -` 确定列数
    - `' UNION SELECT 1,2,3,4,5 -- -` 确定显示位
    - `' UNION SELECT 0,version(),3,4,5 -- -` 爆版本
    - `' UNION SELECT 0,table_name,3,4,5 FROM information_schema.tables WHERE table_schema=database() -- -` 爆表名
    - `' UNION SELECT 0,CONCAT(username,':',password),3,4,5 FROM user -- -` 脱库

#### 修复代码
```java
// BookMapper.java - 改用 #{} 预编译
@Select("SELECT * FROM books WHERE book_name LIKE #{bookName} AND author LIKE #{author}")
List<Book> searchBooksSafe(@Param("bookName") String bookName, @Param("author") String author);
```
```java
// BookService.java - Java 层拼接通配符
return bookMapper.searchBooksSafe(
    nameEmpty ? "%" : "%" + bookName + "%",
    authorEmpty ? "%" : "%" + author + "%"
);
```

#### 修复原理
`#{}` 会将用户输入作为参数值通过 PreparedStatement 传递给数据库，而不是作为 SQL 语法的一部分，从而彻底杜绝 SQL 注入。

---

### 3.2 水平越权（借阅记录接口）

#### 漏洞原理
水平越权（IDOR）的根本原因是后端过度信任前端传递的对象标识参数，没有在服务端校验"当前用户是否有权限访问该资源"。攻击者只需修改 URL 中的 `userId` 或记录 `id`，即可访问他人数据。

#### 漏洞代码（3 处）
```java
// 1. 列表接口：信任前端传的 userId
@GetMapping("/records")
public Result getBorrowRecords(@RequestParam Integer userId) {
    return Result.success(borrowRecordService.getBorrowRecordsByUserId(userId));
}

// 2. 详情接口：不校验记录归属
@GetMapping("/record/{id}")
public Result getBorrowRecordDetail(@PathVariable Integer id) {
    return Result.success(borrowRecordService.getBorrowRecordById(id));
}

// 3. 借书接口：信任前端传的 userId 写库
@PostMapping("/add")
public Result addBorrow(@RequestBody Map<String, Integer> params) {
    borrowRecordService.addBorrow(params.get("userId"), params.get("bookId"));
    return Result.success("借阅成功");
}
```

#### 复现步骤
1. 注册两个账号：user1 (ID=1) 和 user2 (ID=2)
2. 用 user1 登录，正常访问 `/borrow/records?userId=1`
3. Burp 抓包修改参数为 `userId=2` → 成功获取 user2 的借阅记录

#### 修复代码
```java
// 1. 列表接口：从 Session 获取当前用户 ID（姿势 A：数据源替换）
HttpSession session = request.getSession();
User currentUser = (User) session.getAttribute("loginUser");
if (currentUser == null) return Result.error("请先登录");
List<BorrowRecord> records = borrowRecordService.getBorrowRecordsByUserId(currentUser.getId());

// 2. 详情接口：额外校验记录归属（姿势 B：Owner 校验）
BorrowRecord record = borrowRecordService.getBorrowRecordById(id);
if (!record.getUserId().equals(currentUser.getId())) {
    return Result.error("无权查看该记录");
}

// 3. 借书接口：从 Session 获取 userId（姿势 A：数据源替换）
borrowRecordService.addBorrow(currentUser.getId(), bookId);
```

#### 修复原理
- 身份参数（userId）：从服务器端 Session 获取，忽略前端传值
- 资源参数（记录 id）：查出后校验 `record.userId == currentUser.id`

---

### 3.3 敏感信息泄露（登录接口）

#### 漏洞原理
后端接口返回完整数据库实体对象（含 password 字段），Jackson 序列化时把所有 getter 方法转成 JSON 字段，导致明文密码泄露。

#### 漏洞代码
```java
@PostMapping("/login")
public Result login(@RequestBody User user) {
    User loginUser = userService.login(user.getUsername(), user.getPassword());
    return Result.success(loginUser); // 包含明文 password
}
```

#### 复现步骤
1. 登录任意账号
2. F12 → Network → 查看 `/user/login` 接口响应
3. 响应 JSON 中 `data.password` 字段为明文密码

#### 修复代码
```java
// 使用 UserDTO 脱敏，只返回必要字段
UserDTO userDTO = new UserDTO();
userDTO.setId(loginUser.getId());
userDTO.setUsername(loginUser.getUsername());
userDTO.setRole("user");
return Result.success(userDTO);
```

#### 修复原理
通过 DTO 模式将内部实体与外部返回对象解耦，只暴露必要字段，敏感字段完全不返回。

---

### 3.4 任意文件上传（图书封面上传接口）

#### 漏洞原理
1. 后缀校验只做前端，Burp 可绕过
2. 保留原始文件名，存在路径穿越风险
3. 上传目录在 Web 根目录下，脚本文件可被解析执行

#### 漏洞代码
```java
@PostMapping("/upload")
public Result upload(@RequestParam("file") MultipartFile file, HttpServletRequest request) {
    String fileName = file.getOriginalFilename();
    String uploadPath = request.getServletContext().getRealPath("/uploads/");
    File dest = new File(uploadPath + File.separator + fileName);
    file.transferTo(dest);
    return Result.success("/uploads/" + fileName);
}
```

#### 复现步骤
1. 正常上传 jpg 图片，Burp 抓包
2. 修改 `filename="shell.jsp"`，文件内容改为 JSP 木马
3. 上传成功后访问 `/uploads/shell.jsp?cmd=whoami` → 命令执行

#### 修复代码
```java
// 1. 白名单校验（后缀 + MIME Type）
if (!ALLOWED_SUFFIX.contains(suffix) || !ALLOWED_MIME.contains(file.getContentType())) {
    return Result.error("只允许上传 jpg/png/gif 图片");
}
// 2. Magic Number 文件头校验
String magic = bytesToHex(Arrays.copyOfRange(header, 0, 4));
if (!magic.startsWith("FFD8") && !magic.startsWith("89504E47") && !magic.startsWith("47494638")) {
    return Result.error("文件类型不匹配");
}
// 3. UUID 重命名
String newName = UUID.randomUUID().toString() + "." + suffix;
// 4. 目录隔离（不在 Web 根目录下）
String uploadPath = "E:/Code/Library/uploads/images/";
```

#### 修复原理
分层防御：白名单拦截非法后缀 → Magic Number 防图片马 → UUID 防路径穿越 → 目录隔离防解析执行

---

## 四、防御方案总结

| 漏洞类型 | 核心防御手段 | 防御原则 |
|---------|-------------|---------|
| SQL 注入 | 预编译参数 `#{}` | 永不拼接 SQL |
| 水平越权 | Session 身份校验 + Owner 校验 | 永不信任前端 ID |
| 敏感信息泄露 | DTO 脱敏 | 最小权限返回 |
| 任意文件上传 | 白名单 + Magic Number + UUID + 目录隔离 | 分层防御 |

---

## 五、参考资料
- [OWASP Top 10](https://owasp.org/www-project-top-ten/)
- [PortSwigger Web Security Academy](https://portswigger.net/web-security)
- [MyBatis 官方文档](https://mybatis.org/mybatis-3/zh/sqlmap-xml.html)