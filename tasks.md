# 任务清单：补齐未实现功能与接口对接

> 执行顺序即依赖顺序。全部任务已完成并通过验证。

## T1 前端 API 层重写
- [x] `frontend/src/api/article.js`：feed/search/hot-keywords/detail/source-click/comments 分页/draft/publish/visibility/原生 axios 导出
- [x] `frontend/src/api/interaction.js`：互动统一走 `/interaction/*`，新增 dwell 上报入口
- [x] `frontend/src/api/user.js`：文章/收藏/历史客户端归一化，privacy 对接
- 验收：三文件无 `/api/` 前缀残留；`exportArticlePdf` 走原生 axios

## T2 前端 API 索引修复
- [x] `frontend/src/api/index.js`：去重复 `/api`、`unwrap` 解包、`pdfUrl` 改 `/api/article/{id}/pdf`
- [x] 核对 `Admin.vue`、`Create.vue`、`My.vue` 调用点，保持解包后用法一致
- [x] `My.vue` 删除 `http://localhost:8080` 硬编码
- [x] `frontend/src/api/admin.js`：分页归一化、状态字段与驳回理由字段对齐后端
- 验收：管理端/创作页/我的 请求 URL 为 `/api/xxx`，无 `/api/api`

## T3 后端公开接口
- [x] `PublicController` 新增 `GET /api/public/feed`（推荐 + total + personalized）
- [x] `PublicController` 新增 `GET /api/public/hot-keywords`
- 验收：V3、V4

## T4 后端文章接口与权限
- [x] `ArticleController` 新增 `POST /{id}/source-click`
- [x] `ArticleController` 新增 `PUT /{id}/visibility`
- [x] `exportPdf` 增加作者/管理员校验（私密或非通过状态）
- [x] `ArticleService(+Impl)` 新增 `setVisibility`；`updateOriginal` 支持草稿/驳回状态流转
- 验收：V7、V8

## T5 互动计数
- [x] `InteractionServiceImpl.toggleCollect/toggleLike` 返回 `collectCount/likeCount`
- 验收：V6

## T6 隐私统计接口
- [x] `UserController` 新增 `GET /api/user/privacy`（浏览/搜索/收藏计数，仅本人）
- 验收：V5

## T7 浏览时长端到端
- [x] `init.sql`：`user_behavior` 增加 `duration`
- [x] 已有库执行 `ALTER TABLE user_behavior ADD COLUMN duration ...`（已执行并验证）
- [x] `UserBehavior` 增加 `duration`
- [x] `BehaviorService(+Impl)`：`recordDwell`、`listHotKeywords`，`listMyBehaviors` 输出 `duration`
- [x] `BehaviorController`：`POST /api/behavior/dwell`
- [x] `ArticleDetail.vue`：进入计时、离开/隐藏上报（>=3s，<=7200s，仅登录）
- 验收：V9

## T8 兼容性收尾
- [x] `Result` 增加 `getMsg()` 兼容前端读取
- [x] `JwtUtil` 修复密钥 base64 解码导致的登录失败（`Illegal base64 character: '-'`）
- 验收：错误提示与登录均正常

## T9 构建与联调验证
- [x] 后端 `mvn -q -DskipTests compile`（V1）
- [x] 前端 `npx vite build`（V2）
- [x] curl 验证 V3–V8
- [x] 浏览器走查 V10、V11
- 验收：全部通过
