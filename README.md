# 计算机技术知识聚合与创作分享平台

面向计算机专业在校学生的一站式技术学习平台：聚合外部技术资源检索、个性化推荐、原创博客/论文创作、互动收藏、PDF 导出与隐私管控。

## 技术栈

| 层 | 技术 |
|---|---|
| 后端 | SpringBoot 2.7.18、MyBatis-Plus 3.5.7、MySQL 8.0、Redis 6.x、JWT (jjwt 0.11.5)、MD5 加密、openhtmltopdf 导出 PDF、Lombok |
| 前端 | Vue3、Vite 5、Element-Plus、Axios、Pinia、Vue Router、wangEditor 5 富文本编辑器 |
| 架构 | 前后端分离（B/S），RESTful 接口 |

## 目录结构

```
tech-share-platform/
├── backend/                       后端 SpringBoot 工程
│   ├── pom.xml
│   └── src/main/
│       ├── java/com/techshare/
│       │   ├── TechShareApplication.java      启动类
│       │   ├── common/Result.java             统一响应体
│       │   ├── config/                        配置（跨域、MyBatis-Plus、Redis）
│       │   ├── controller/                    接口层
│       │   ├── entity/                        实体
│       │   ├── mapper/                        Mapper
│       │   ├── service/                       业务接口
│       │   │   └── impl/                      业务实现
│       │   └── utils/                         工具（JWT、MD5）
│       └── resources/
│           ├── application.yml                配置文件
│           ├── mapper/                        MyBatis XML
│           └── db/init.sql                    建表脚本
├── frontend/                      前端 Vue3 工程
│   ├── package.json
│   ├── vite.config.js           （/api 代理到 8080）
│   ├── index.html
│   └── src/
│       ├── main.js
│       ├── App.vue
│       ├── api/request.js       axios 封装
│       ├── router/              路由
│       └── views/               页面
└── README.md
```

## 运行环境

- JDK 1.8（推荐，与 SpringBoot 2.7 匹配）
- Maven 3.6+
- Node.js 18+、npm 9+
- MySQL 8.0（先执行 `resources/db/init.sql` 建库建表）
- Redis 6.x

## 启动方式

### 1. 初始化数据库

```bash
# 先启动 MySQL，再执行
mysql -u root -p < backend/src/main/resources/db/init.sql
```

### 2. 启动后端

```bash
cd backend
mvn spring-boot:run
```

访问 `http://localhost:8080/api/health` 返回 `{"code":200,...}` 即正常。

### 3. 启动前端

```bash
cd frontend
npm install
npm run dev
```

访问 `http://localhost:5173`，页面显示"后端连通性：正常"即打通。

## 已实现接口骨架

| 接口 | 方法 | 说明 |
|---|---|---|
| `/api/health` | GET | 健康检查 |
| `/api/user/register` | POST | 注册（MD5 加密入库） |
| `/api/user/login` | POST | 登录（返回 JWT token） |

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

- `master`：稳定基线，只接受合并
- `dev/名字拼音`：各人开发分支，如 `dev/wangbozheng`
- 提交信息格式：`feat: 完成xx` / `fix: 修复xx` / `docs: 文档xx`

日常流程：

```bash
git pull origin master
git add .
git commit -m "feat: 完成用户登录接口"
git push origin dev/你的名字拼音
```

## 目录约定

- 后端只改 `backend/`
- 前端只改 `frontend/`
- 数据库脚本统一放 `backend/src/main/resources/db/`
