# Changelog

格式基于 [Keep a Changelog](https://keepachangelog.com/zh-CN/1.1.0/) 。

---

## [1.1.0] - 2026-08-24

### Added
- 新增第 4 个漏洞场景：任意文件上传（FileController + UploadView.vue）
- 新增 `UserDTO.java` 数据传输对象，用于敏感信息脱敏
- 新增 `SECURITY_AUDIT.md` 统一漏洞审计报告
- 新增图书封面上传页面及路由（`/upload`）

### Changed
- 实体类包名重构：`shujvku` → `entity`（符合 Java 命名规范）
- 完善 BorrowRecordController：补充详情接口和借书接口的越权漏洞场景
- 整理所有漏洞代码：漏洞版 + 修复版对照注释

---

## [1.0.0] - 2026-08-21

### Added
- 基于 SpringBoot + Vue 的图书管理系统核心功能
    - 用户登录注册
    - 图书搜索（分页）
    - 借阅记录查询与详情
    - 新增借阅
- 故意植入 4 类 Web 安全漏洞场景
    - SQL 注入（MyBatis `${}` 拼接）
    - 水平越权（信任前端 userId）
    - 敏感信息泄露（返回明文密码）
    - 任意文件上传（仅前端校验）