# 验收清单

| 编号 | 检查项 | 结果 | 证据 |
|------|--------|------|------|
| V1 | 后端编译 | [x] | `mvn -q -DskipTests compile` 通过 |
| V2 | 前端构建 | [x] | `npx vite build` 通过 |
| V3 | `/api/public/feed` | [x] | `code=200`，返回 `list/total/personalized` |
| V4 | `/api/public/hot-keywords` | [x] | `list:[{keyword,count}]` |
| V5 | `/api/user/privacy` | [x] | `browseHistoryCount/searchHistoryCount/collectCount` |
| V6 | 收藏/点赞 toggle 计数 | [x] | `{collected:true,collectCount:62}`、`{liked:true,likeCount:15}` |
| V7 | 文章可见性切换 | [x] | `visibility:0 → 1` 均返回正确 |
| V8 | 私密文章导出鉴权 | [x] | 匿名 401，作者 200（514 bytes） |
| V9 | 浏览时长上报 | [x] | `user_behavior` 新增 `duration=9` 记录 |
| V10 | 管理后台接口 | [x] | stats/users/articles/categories/sources 均正常返回 |
| V11 | 首页/个人中心页面 | [x] | 浏览器走查通过，无错误提示 |
| V12 | 本轮聚焦单元测试 | [x] | `mvn -q test` 通过，共 12 个测试，覆盖文章权限、审核流转约束与分类历史清空 |
| V13 | 本轮前端生产构建 | [x] | `npm run build` 通过，1714 个模块完成转换；仅有既存大 chunk 提示 |
| V14 | 本轮接口与浏览器验收 | [x] | 运行库 `content_source` 三列迁移完成；95 项端到端接口检查通过，覆盖权限/PDF、审核重审、搜索排序、推荐、统计、历史清空及分类来源 CRUD；首页、编辑器、个人中心、`/admin/taxonomy` 浏览器走查无控制台错误；临时数据已清理 |
