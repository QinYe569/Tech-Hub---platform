# 计算机技术知识聚合与创作分享平台

面向计算机专业在校学生的一站式技术学习平台：聚合外部技术资源检索、个性化推荐、原创博客/论文创作、互动收藏、PDF 导出与隐私管控。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | SpringBoot 2.7.x、MyBatis-Plus、MySQL 8.0、Redis 6.x、JWT、MD5 |
| 前端 | Vue3、Vite、Element-Plus、Axios、Pinia、Vue Router |
| 架构 | 前后端分离（B/S），RESTful 接口 |

## 目录结构

```
tech-share-platform/
├── backend/                 后端 SpringBoot 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/techshare/
│       │   ├── TechShareApplication.java   启动类
│       │   ├── common/Result.java          统一响应体
│       │   └── controller/                 接口层
│       └── resources/application.yml       配置文件
├── frontend/                前端 Vue3 工程
│   ├── package.json
│   ├── vite.config.js       （已配置 /api 代理到 8080）
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/request.js   axios 封装
│       ├── router/          路由
│       └── views/Home.vue   示例首页
└── README.md
```

## 运行环境

- JDK 1.8（推荐，与 SpringBoot 2.7 匹配）
- Maven 3.6+
- Node.js 18+、npm 9+
- MySQL 8.0、Redis 6.x（数据库相关模块开发时再启动）

## 启动方式

### 后端

```bash
cd backend
mvn spring-boot:run
```

启动后访问 http://localhost:8080/api/health ，返回 `{"code":200,"message":"success","data":"ok"}` 即正常。

### 前端

```bash
cd frontend
npm install
npm run dev
```

访问 http://localhost:5173 ，页面显示"后端连通性：正常"即说明前后端联调打通。

## 团队分工

| 成员 | 方向 | 负责模块 |
|---|---|---|
| 罗潇 | 后端 | 收藏点赞评论、推荐算法、PDF 导出、后台管理接口 |
| 王博正 | 后端 | 注册登录、Token 认证、MD5 加密、隐私管理接口 |
| 虎新锐 | 后端 | 资源聚合检索、分类与难度筛选接口 |
| 于家全 | 前端 | 首页、搜索页、资源详情页、推荐页 |
| 苏菲娅 | 前端 | 登录注册页、个人中心、富文本编辑页、样式 |
| 倪金荣 | 前端 / 测试文档 | 文档维护、测试用例、集成测试 |

## Git 协作规范

- `master`：稳定基线，只接受合并，不直接开发
- `dev/名字拼音`：各人开发分支，如 `dev/wangbozheng`
- 提交信息写清做了什么，例如 `feat: 完成用户登录接口`

日常流程：

```bash
# 开始开发前先同步
git pull origin master

# 写完后提交推送
git add .
git commit -m "feat: 完成用户登录接口"
git push origin dev/你的名字拼音
```

## 目录约定

- 后端同学只改 `backend/`
- 前端同学只改 `frontend/`
- 数据库脚本统一放 `backend/src/main/resources/db/`

## 文档

需求规格说明书、概要设计说明书、详细设计说明书、测试报告等项目文档由倪金荣统一维护。
