# 阅读训练平台后台扩展

本项目基于若依前后端分离版 `RuoYi-Vue` 的 `springboot2` 分支扩展，增加了“阅读平台”后台和网页版管理能力。

## 新增能力

- 阅读看板：文章总数、今日打卡、活跃学生、发放积分、正确率。
- 文章管理：英语/语文短文维护，支持年级、难度、正文、词汇 JSON、题目 JSON。
- 打卡记录：查询学生打卡、正确率、阅读时长、积分，并支持导出。

## 数据库

先导入若依原始 SQL：

```text
sql/ry_20260417.sql
sql/quartz.sql
```

再导入阅读平台扩展 SQL：

```text
sql/read_platform.sql
```

导入后，管理员登录后台会看到“阅读平台”菜单。

## 后端

```bash
mvn -pl ruoyi-admin -am -DskipTests compile
```

启动类：

```text
ruoyi-admin/src/main/java/com/ruoyi/RuoYiApplication.java
```

主要接口：

```text
GET    /reading/dashboard
GET    /reading/article/list
POST   /reading/article
PUT    /reading/article
DELETE /reading/article/{articleIds}
GET    /reading/checkin/list
DELETE /reading/checkin/{checkinIds}
```

## 前端

```bash
cd ruoyi-ui
npm install
npm run dev
```

生产构建：

```bash
npm run build:prod
```

新增前端页面：

```text
src/views/reading/dashboard/index.vue
src/views/reading/article/index.vue
src/views/reading/checkin/index.vue
```
