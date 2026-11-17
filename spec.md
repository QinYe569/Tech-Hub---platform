# 规格：补齐技术资源聚合平台「未实现功能与接口对接」

- 项目：`d:\j1\project25\tech-share-platform`
- 技术栈：Vue3 + Element Plus / Spring Boot 2.7.18 + MyBatis-Plus / MySQL `tech_share_platform`
- 约束：不改页面视觉风格，只补功能与修复接口对接；不新增文档类页面
- 目标：让首页推荐、搜索、详情、互动、个人中心、创作、管理后台全部可用，补齐浏览时长与隐私保护缺口

---

## 1. 现状问题（已核实）

| # | 问题 | 证据 |
|---|------|------|
| P1 | `request.js` baseURL=`/api`，`api/index.js` 路径又带 `/api`，实际变 `/api/api/...` 全部 404 | `frontend/src/api/request.js:6`、`frontend/src/api/index.js:5-56` |
| P2 | `api/index.js` 返回整包，但页面按已解包使用（`data.records`、`detail.title`、`await adminApi.stats()`） | `My.vue:137`、`Admin.vue:193-212`、`Create.vue:90-113` |
| P3 | `api/article.js`、`api/interaction.js`、`api/user.js` 路径多数后端不存在 | 三个文件全文 |
| P4 | 首页需要 `/public/feed` 与 `/public/hot-keywords`，后端没有 | `Home.vue:140-160` |
| P5 | PDF 导出无作者/管理员校验，私密文章可被任意导出 | `ArticleController.java:64-82` |
| P6 | 点赞/收藏 toggle 不返回计数 | `InteractionServiceImpl.java:56-71,93-108` |
| P7 | 更新文章不处理 `status`，草稿/驳回无法提交审核 | `ArticleServiceImpl.java:127-156` |
| P8 | 浏览时长无字段、无接口、无上报 | `UserBehavior.java`、`init.sql:198-214`、`BehaviorController.java` |
| P9 | 个人中心隐私统计字段后端不提供 | `Personal.vue:171-181` |
| P10 | `My.vue` 硬编码 `http://localhost:8080` 且 `pdfUrl` 双 `/api` | `My.vue:168`、`api/index.js:20` |

---

## 2. 范围

**纳入**：P1–P10 全部修复与补齐；浏览时长端到端；导出权限校验。

**不纳入**：真实爬虫抓取（项目合规开关默认关闭）、密码加密算法变更（保持 MD5）、UI 改版、部署脚本。

---

## 3. 详细设计

### 3.1 前端 API 层

#### 3.1.1 `frontend/src/api/article.js`（重写，路径均不带 `/api` 前缀）

| 函数 | 请求 | 返回归一化 |
|------|------|-----------|
| `getRecommend({pageNum,pageSize,categoryId,difficulty})` | `GET /public/feed?page&size&categoryId&difficulty` | 后端直接返回 `{list,total,personalized}` |
| `searchArticles({keyword,categoryId,difficulty,pageNum,pageSize})` | `GET /public/search?keyword&categoryId&difficulty&page&size` | `records → list`，保留 `total` |
| `getHotKeywords(limit=10)` | `GET /public/hot-keywords?limit` | `{list:[{keyword,count}]}` |
| `getArticleDetail(id)` | `GET /public/articles/{id}` | 原样 |
| `recordSourceClick(id)` | `POST /article/{id}/source-click` | 失败可静默（`.catch(() => {})`） |
| `getComments(id,{pageNum,pageSize})` | `GET /interaction/comments/{id}` | 后端数组 → 客户端分页成 `{list,total}` |
| `saveDraft(payload)` | 有 `articleId` → `PUT /article`（`status:-1`）；否则 `POST /article`（`status:-1`） | `{articleId}` |
| `publishArticle(payload)` | 有 `articleId` → `PUT /article`（`status:0`）；否则 `POST /article`（`status:0`） | `{articleId}` |
| `setArticleVisibility(id,visibility)` | `PUT /article/{id}/visibility` body `{visibility}` | `{visibility}` |
| `exportArticlePdf(id)` | 原生 `axios.get('/api/article/{id}/pdf', {responseType:'blob', headers:{Authorization}})` | `{contentBase64,fileName,contentType}` |

说明：导出必须绕过 `request.js` 拦截器（blob 会被判为格式错误），用 `src/utils/download.js` 现有 `downloadBase64File` 落地。

#### 3.1.2 `frontend/src/api/interaction.js`（重写）

- `likeArticle` / `unlikeArticle` → 均 `POST /interaction/like/{id}`
- `collectArticle` / `uncollectArticle` → 均 `POST /interaction/collect/{id}`
- `addComment(articleId, content)` → `POST /interaction/comment`，body 形状按 `InteractionController` 实际签名对齐
- `deleteComment(commentId)` → `DELETE /interaction/comment/{commentId}`

#### 3.1.3 `frontend/src/api/user.js`（重写）

| 函数 | 请求 | 归一化 |
|------|------|--------|
| `register` | `POST /user/register` | 原样 |
| `login` | `POST /user/login` | 原样 |
| `adminLogin` | `POST /user/login` | 原样（`AdminLogin.vue` 已在前端校验 `role===1`） |
| `getProfile` | `GET /user/profile` | 原样 |
| `getMyArticles({status,pageNum,pageSize})` | `GET /article/mine?page&size&status` | `records → list` |
| `getMyCollects({pageNum,pageSize})` | `GET /interaction/collects/mine` | 数组 → 客户端分页 `{list,total}` |
| `getHistory({behaviorType,pageNum,pageSize})` | `GET /behavior/mine` | 数组 → 过滤 `behaviorType` 后客户端分页 `{list,total}` |
| `clearHistory` | `DELETE /behavior/mine` | 原样 |
| `getPrivacy` | `GET /user/privacy`（新增后端） | 原样 |

#### 3.1.4 `frontend/src/api/index.js`（修复）

- 所有路径去掉重复的 `/api` 前缀（保持 `request` 的 `baseURL='/api'`）。
- 增加 `unwrap = p => p.then(r => (r && r.code === 200 ? r.data : null))`；分页函数返回 `{records,total}` 或直接数组，匹配 `Admin.vue / Create.vue / My.vue` 的现有用法。
- `articleApi.pdfUrl` 改为 `/api/article/{id}/pdf`（浏览器同源路径，交给 Vite 代理）。

#### 3.1.5 `frontend/src/views/My.vue`

- `exportPdf` 内 URL 改为 `articleApi.pdfUrl(row.articleId)`，删除硬编码 `http://localhost:8080`。

#### 3.1.6 `frontend/src/views/ArticleDetail.vue`

- 进入页面记录 `startAt = Date.now()`；`onBeforeUnmount` 与 `visibilitychange(hidden)` 时计算秒数。
- 秒数 `< 3` 不上报；`> 7200` 截断为 7200。
- 仅 `isLoggedIn()` 时 `POST /behavior/dwell` body `{articleId, duration}`，失败静默。
- 路由 `params.id` 变化时重置计时。

### 3.2 后端改动

#### 3.2.1 `PublicController`

```java
@GetMapping("/feed")
Result<Map<String,Object>> feed(page=1, size=10, categoryId, difficulty)
```
- `page==1 && categoryId==null && difficulty==null`：`getRecommendations(size)` 作为 `list`，`total = count(status=1, visibility=1)`，`personalized = UserContext.getUserId()!=null`
- 其他情况：`pagePublicArticles` → `list=records, total, personalized=false`

```java
@GetMapping("/hot-keywords")
Result<Map<String,Object>> hotKeywords(limit=10)   // {list:[{keyword,count}]}
```
数据来自 `behaviorService.listHotKeywords(limit)`。

#### 3.2.2 `ArticleController`

- `POST /{id}/source-click`：校验文章存在且 `resourceMode==2`；`recordBehavior(4, id, sourceId, null)`；返回 `{sourceUrl, sourceId}`；未登录也允许（`user_id` 可空）。
- `PUT /{id}/visibility`：body `{visibility}`（只允许 0/1）；调用新增 `articleService.setVisibility(id, visibility)`，返回 `{visibility}`。
- `exportPdf` 增加权限校验：当 `visibility==0 || status!=1` 时，要求当前用户是作者或管理员，否则 `403`；未登录返回 `401`。

#### 3.2.3 `ArticleService` / `ArticleServiceImpl`

- 新增 `Map<String,Object> setVisibility(Long articleId, Integer visibility)`：作者或管理员才可改；更新后返回 `{visibility}`。
- `updateOriginal` 增加：当 `article.getStatus()!=null` 且原状态为 `-1`（草稿）或 `2`（驳回）时，写入新 `status`（`0` 待审核 / `1` 直发），实现「保存草稿 / 提交审核 / 修改后重投」。

#### 3.2.4 `InteractionServiceImpl`

- `toggleCollect` 结果补 `collectCount`，`toggleLike` 结果补 `likeCount`（更新后重新查一次文章冗余计数）。
- 顺带在 `listComments` 不变（数组由前端分页）。

#### 3.2.5 `UserController`

- 新增 `GET /api/user/privacy`，返回：
  - `browseHistoryCount` = `user_behavior.behavior_type=1` 条数
  - `searchHistoryCount` = `behavior_type=2` 条数
  - `collectCount` = `user_collect` 条数
- 依赖注入 `UserBehaviorMapper`、`UserCollectMapper`，仅统计 `UserContext.getUserId()` 本人数据。

#### 3.2.6 浏览时长后端

- `UserBehavior` 增加 `private Integer duration;`
- `BehaviorService` 增加：
  - `void recordDwell(Long articleId, Integer duration)`
  - `List<Map<String,Object>> listHotKeywords(int limit)`
- `BehaviorServiceImpl`：
  - `recordDwell`：未登录直接返回；`duration<=0` 返回；截断到 `[1,7200]`；写 `behavior_type=1` + `duration`
  - `listHotKeywords`：`select search_keyword as keyword, COUNT(*) as count ... group by search_keyword order by count desc limit N`
  - `listMyBehaviors` 返回增加 `duration`
- `BehaviorController` 新增 `POST /api/behavior/dwell`，body `{articleId,duration}`。

### 3.3 数据库

`init.sql` 的 `user_behavior` 建表语句在 `behavior_type` 后新增：

```sql
`duration` INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒），浏览行为使用',
```

已存在的库执行：

```sql
ALTER TABLE user_behavior ADD COLUMN duration INT NOT NULL DEFAULT 0 COMMENT '停留时长（秒）' AFTER behavior_type;
```

### 3.4 一致性细节

- `Result` 字段名 `message`；前端部分提示读 `msg`。为兼容，`Result` 增加 `public String getMsg() { return message; }`（Jackson 会同时输出 `msg` 与 `message`），不改前端。
- 所有新增接口返回体保持 `{code,message,data}`。

---

## 4. 验收标准

| 编号 | 验证动作 | 期望 |
|------|----------|------|
| V1 | `mvn -q -DskipTests compile`（backend） | BUILD SUCCESS |
| V2 | `npx vite build`（frontend） | 构建成功无报错 |
| V3 | `GET /api/public/feed?page=1&size=6` | `code=200`，含 `list/total/personalized` |
| V4 | `GET /api/public/hot-keywords?limit=10` | `code=200`，`list` 元素含 `keyword/count` |
| V5 | demo 登录后 `GET /api/user/privacy` | 三个计数字段存在 |
| V6 | demo 对文章 1 `POST /api/interaction/collect/1` | `data` 含 `collected/collectCount` |
| V7 | demo `PUT /api/article/{自己的id}/visibility` | `data.visibility` 正确 |
| V8 | 用 demo 导出他人私密文章 `GET /api/article/{id}/pdf` | HTTP 403 |
| V9 | 登录后浏览详情页 >3 秒再离开 | `user_behavior` 新增 `duration>0` 记录 |
| V10 | 管理后台用户/文章/分类/来源列表 | 不再 404，数据正常渲染 |
| V11 | 首页/搜索/个人中心/创作页 | 无「后端返回格式不正确」与空列表异常 |

---

## 5. 风险与处理

- 后端以 `spring-boot:run` 在跑，改 Java 后需重启进程（无 devtools 热加载）。
- `api/index.js` 改为解包后，若某页面仍用 `res.code` 判断会失效：执行时逐个核对 `Admin.vue / Create.vue / My.vue` 的调用点并按需改为 `if (!data) ...`。
- 评论接口 body 形状需在执行前读取 `InteractionController` 对齐，避免 400。
- `ALTER TABLE` 需要本机 mysql 客户端；若不可用，则在文档中说明重跑 `init.sql` 或在 Navicat 执行该语句。

---

## 6. 变更文件清单

**前端**
- `frontend/src/api/article.js`（重写）
- `frontend/src/api/interaction.js`（重写）
- `frontend/src/api/user.js`（重写）
- `frontend/src/api/index.js`（修路径/解包/pdfUrl）
- `frontend/src/views/My.vue`（PDF 地址）
- `frontend/src/views/ArticleDetail.vue`（停留时长上报）

**后端**
- `controller/PublicController.java`（feed、hot-keywords）
- `controller/ArticleController.java`（source-click、visibility、导出鉴权）
- `controller/BehaviorController.java`（dwell）
- `controller/UserController.java`（privacy）
- `service/ArticleService.java` + `service/impl/ArticleServiceImpl.java`（setVisibility、status 流转）
- `service/BehaviorService.java` + `service/impl/BehaviorServiceImpl.java`（recordDwell、listHotKeywords、duration 输出）
- `service/impl/InteractionServiceImpl.java`（toggle 计数）
- `entity/UserBehavior.java`（duration）
- `common/Result.java`（getMsg 兼容）
- `resources/db/init.sql`（duration 列）
