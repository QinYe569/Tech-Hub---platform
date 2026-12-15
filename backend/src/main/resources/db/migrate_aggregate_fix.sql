-- 聚合资源数据修订：
-- 1) 早期演示数据里的原文链接是占位地址（juejin.cn/post/7000000000000000001 等），点开必然 404，
--    这里统一替换为经过 HTTP 探测可访问的真实文档地址；
-- 2) 为每篇链接型资源补齐“内容速览”，详情页在“阅读原文”上方以要点列表展示。
-- 执行：mysql -uroot -p tech_share_platform < migrate_aggregate_fix.sql

-- 前端
UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/vue3/vue3-composition-api.html',
    content_note = '讲清 setup 语法糖与 ref/reactive 在响应式上的差别\n对比选项式 API，说明组合式在逻辑复用上的优势\n给出把通用逻辑抽成组合式函数的完整示例'
WHERE article_id = 1;

UPDATE article SET source_id = 4, source_url = 'https://developer.mozilla.org/zh-CN/docs/Web/CSS/CSS_grid_layout',
    content_note = '用 fr / auto / minmax 讲清网格轨道与列宽的定义方式\n覆盖 grid-template-areas 命名区域与响应式重排\n对比 Flex 与 Grid 的适用场景和常见踩坑点'
WHERE article_id = 2;

UPDATE article SET source_id = 4, source_url = 'https://element-plus.org/zh-CN/component/form',
    content_note = '说明 rules 的声明式写法与 trigger 的触发时机\n覆盖自定义校验函数、异步校验与跨字段联动\n给出动态增删表单项后重置校验状态的方案'
WHERE article_id = 3;

-- 后端
UPDATE article SET source_id = 4, source_url = 'https://docs.spring.io/spring-boot/reference/using/auto-configuration.html',
    content_note = '从 @SpringBootApplication 拆解组合注解各自承担的职责\n讲清自动配置类清单的加载链路与覆盖优先级\n说明 @Conditional 系列注解如何决定装配是否生效'
WHERE article_id = 4;

UPDATE article SET source_id = 4, source_url = 'https://baomidou.com/plugins/pagination/',
    content_note = '说明分页插件必须在内置拦截器之前注册的原因\n解释 count 语句被错误优化后出现的分页偏差\n给出多表联查时手写 countSql 的处理办法'
WHERE article_id = 5;

UPDATE article SET source_id = 4, source_url = 'https://jwt.io/introduction',
    content_note = '拆解 header.payload.signature 三段结构与签名校验过程\n说明无状态鉴权下 token 过期与续期的处理方式\n提醒 payload 可被 Base64 解码，不能放敏感信息'
WHERE article_id = 6;

UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/w3cnote/restful-architecture.html',
    content_note = '用名词复数定义资源路径，把动作交给 HTTP 方法\n给出状态码、分页参数与错误响应的统一约定\n说明幂等性对 PUT 与 DELETE 接口的设计约束'
WHERE article_id = 7;

-- 数据库
UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/mysql/mysql-index.html',
    content_note = '归纳最左前缀、隐式类型转换、函数包裹等失效场景\n用 EXPLAIN 的 type/key/rows 判断是否真正命中索引\n给出改写 SQL 与补充联合索引的对应策略'
WHERE article_id = 8;

UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/mysql/mysql-transaction.html',
    content_note = '对比四种隔离级别与脏读、不可重复读、幻读的对应关系\n讲清 undo log 版本链与 ReadView 的可见性判断\n说明快照读与当前读的差异及加锁范围'
WHERE article_id = 9;

UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/redis/redis-tutorial.html',
    content_note = '区分穿透（查不存在）、击穿（热点过期）、雪崩（批量同时过期）\n给出布隆过滤器、互斥重建、过期时间打散的组合方案\n讨论缓存与数据库双写一致性的取舍'
WHERE article_id = 10;

UPDATE article SET source_id = 4, source_url = 'https://dev.mysql.com/doc/refman/8.0/en/slow-query-log.html',
    content_note = '说明 slow_query_log 与 long_query_time 的开启方式\n用 mysqldumpslow / pt-query-digest 归并同类慢 SQL\n给出从执行计划到索引调整的完整定位流程'
WHERE article_id = 11;

-- 算法
UPDATE article SET source_id = 15, source_url = 'https://oi-wiki.org/dp/',
    content_note = '按状态定义、转移方程、边界条件、遍历顺序四步建模\n用爬楼梯讲清记忆化搜索到递推的等价转换\n用 0-1 背包说明一维滚动数组的遍历方向'
WHERE article_id = 12;

UPDATE article SET source_id = 15, source_url = 'https://oi-wiki.org/basic/binary/',
    content_note = '归纳闭区间、左闭右开等四种写法各自的循环不变量\n说明 mid 取整方向对死循环的影响\n给出查找左右边界的统一模板与常见边界陷阱'
WHERE article_id = 13;

UPDATE article SET source_id = 15, source_url = 'https://oi-wiki.org/graph/shortest-path/',
    content_note = '对比 Dijkstra、Bellman-Ford、SPFA、Floyd 的适用条件\n说明堆优化 Dijkstra 的复杂度与为何不能处理负权边\n给出 SPFA 判负环的入队计数方法'
WHERE article_id = 14;

-- 操作系统与运维
UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/docker/docker-tutorial.html',
    content_note = '讲清镜像分层、容器可写层与数据卷三者的关系\n给出 Dockerfile 常用指令与多阶段构建示例\n说明端口映射、网络模式与容器互联方式'
WHERE article_id = 15;

UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/nginx/nginx-install-setup.html',
    content_note = '说明 proxy_pass 结尾是否带斜杠对转发路径的影响\n给出 upstream 权重、ip_hash、least_conn 的负载均衡配置\n补充超时、缓存与 WebSocket 升级所需的请求头'
WHERE article_id = 16;

UPDATE article SET source_id = 14, source_url = 'https://www.runoob.com/linux/linux-command-manual.html',
    content_note = '按 CPU、内存、磁盘、网络四类归集高频排查命令\n给出 top / vmstat / iostat / ss 的典型指标判读方法\n说明定位 Java 进程高占用的排查顺序'
WHERE article_id = 17;

-- 人工智能
UPDATE article SET source_id = 4, source_url = 'https://www.promptingguide.ai/zh',
    content_note = '拆解文档切分、向量化、召回、重排、生成五步链路\n说明 chunk 大小与重叠比例对召回质量的影响\n给出召回率与答案忠实度的评估指标'
WHERE article_id = 18;

UPDATE article SET source_id = 4, source_url = 'https://scikit-learn.org/stable/modules/linear_model.html',
    content_note = '用偏差-方差权衡解释过拟合的成因与表现\n对比 L1 / L2 正则的稀疏性与权重收缩效果\n说明 Dropout、早停、数据增强等补充手段的适用场景'
WHERE article_id = 19;

UPDATE article SET source_id = 4, source_url = 'https://jalammar.github.io/illustrated-transformer/',
    content_note = '用 Q / K / V 讲清自注意力的计算过程\n说明多头注意力与位置编码各自解决什么问题\n梳理编码器-解码器结构在翻译任务中的信息流'
WHERE article_id = 20;

UPDATE article SET source_id = 4, source_url = 'https://pandas.pydata.org/docs/user_guide/10min.html',
    content_note = '覆盖读写、筛选、分组聚合、合并四类高频操作\n说明 loc/iloc 与链式赋值容易踩的坑\n给出透视表与时间序列重采样的写法'
WHERE article_id = 21;

UPDATE article SET source_id = 4, source_url = 'https://cn.vitejs.dev/guide/why.html',
    content_note = '说明开发期基于 ESM 的按需编译与依赖预构建机制\n对比 Webpack 全量打包在冷启动耗时上的差异\n讲清生产构建由 Rollup 完成与 Tree-shaking 的生效条件'
WHERE article_id = 22;

-- 官方文档类
UPDATE article SET source_id = 4, source_url = 'https://docs.spring.io/spring-boot/index.html',
    content_note = '起步依赖如何通过 dependencyManagement 统一版本\n自动配置类的生效条件与自定义覆盖的优先级\n配置文件加载顺序与外部化配置的用法'
WHERE article_id = 27;

UPDATE article SET source_id = 4, source_url = 'https://dev.mysql.com/doc/refman/8.0/en/explain-output.html',
    content_note = 'EXPLAIN 各列含义与访问类型从优到劣的排序\n覆盖索引、索引下推对回表次数的削减\n执行计划与实测耗时不一致时的排查方向'
WHERE article_id = 28;

-- 按新链接重算去重键，保证唯一索引一致
UPDATE article SET dedupe_hash = MD5(source_url) WHERE resource_mode = 2;