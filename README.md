# 游戏陪玩订单评价系统（gameplay-order-system）

《Java EE 及高级开发》个人项目。技术基线固定为 **JavaEE 8（javax.*）+ Tomcat 9 + JDK 8 + Maven + MySQL 8**，不使用 Jakarta EE 9+，不使用 Tomcat 10+。

## 一、项目简介

面向游戏陪玩场景的订单管理系统，覆盖题目要求的五个部分：**陪玩账号 / 下单 / 接单 / 评价 / 结算**。注册用户登录后可以维护陪玩师信息、下单预约陪玩服务；系统对预约时间、陪玩时长、金额计算、状态流转、评价资格与结算口径做服务端校验。

## 二、技术栈

| 层次 | 选型 |
| --- | --- |
| Web 容器 | Apache Tomcat 9.0.122 |
| JDK | OpenJDK 1.8.0_504（Temurin） |
| 构建 | Maven 3.9.16，打包方式 war |
| 视图 | JSP 2.3 + JSTL 1.2（`javax.servlet.jsp.jstl`） |
| 控制层 | Servlet 4.0（`javax.servlet.*`，注解 `@WebServlet`） |
| 持久层 | 原生 JDBC + `PreparedStatement`（无 ORM，便于看清 SQL） |
| 数据库 | MySQL 8.0.45，库名 `gameplayorder`，字符集 utf8mb4 |

## 三、核心功能

1. 登录 / 注销：密码 MD5 摘要比对，登录后写 `HttpSession`，登录成功更换会话 ID。
2. 访问控制：`AuthFilter` 拦截 `/playmates`、`/playmate/*`、`/orders`、`/order/*`、`/review/*`、`/reviews`、`/settlement`，未登录跳登录页并携带原目标地址。
3. 陪玩账号：列表、新增（昵称非空、时薪 1~999 元）。
4. 下单：列表、下单。业务规则：预约时间必须晚于当前时间且不超过 30 天；时长 1~8 小时；总金额由服务端按“时薪 × 时长”计算；同一陪玩师同一时间不得有两笔未完成订单。
5. 接单：订单状态机 0 待接单 → 1 进行中 → 2 已完成，用 `UPDATE ... WHERE id=? AND status=?` 条件更新，非法流转与重复点击都会被拦。
6. 评价：只有已完成的订单可评价，评分 1~5，一单只能评一次（唯一索引 `uk_order` 兜底）；评价列表按时间倒序。
7. 结算：按陪玩师汇总已完成订单的单数、时长、金额与平均评分；结算在事务内完成“统计金额 + 标记 settled”，已结算订单不重复计入。

## 三之一、状态与结算口径

| 字段 | 取值 | 含义 |
| --- | --- | --- |
| `orders.status` | 0 / 1 / 2 / 3 | 待接单 / 进行中 / 已完成 / 已取消 |
| `orders.settled` | 0 / 1 | 未结算 / 已结算（只有 status=2 的订单参与结算） |
| `review.score` | 1~5 | 评分，`review.order_id` 唯一 |

## 四、本地开发启动方式

```bash
# 1. 初始化数据库
mysql -uroot -p < db/lab2_playmate.sql
mysql -uroot -p < db/lab3_user.sql
mysql -uroot -p < db/lab5_orders.sql
mysql -uroot -p < db/lab6_review.sql
mysql -uroot -p < db/lab7_settle.sql

# 2. 构建 WAR
mvn clean package

# 3. 部署到 Tomcat 9
copy target\gameplay.war %CATALINA_HOME%\webapps\

# 4. 启动并访问
%CATALINA_HOME%\bin\startup.bat
# http://localhost:8080/gameplay/login  测试账号 admin / 123456
```

部署细节见 [DEPLOY.md](DEPLOY.md)。

## 五、目录结构

```
gameplay-order-system
├── db/                       数据库初始化脚本
├── src/main/java/com/kmu/gameplay
│   ├── dao/                  JDBC 数据访问
│   ├── entity/               实体
│   ├── exception/            业务异常
│   ├── filter/               编码、登录过滤器
│   ├── service/              业务规则
│   ├── util/                 数据库工具
│   └── web/                  Servlet 控制器
├── src/main/resources/db.properties
├── src/main/webapp/WEB-INF/views   JSP 视图（JSTL/EL）
└── pom.xml
```

## 六、说明

- 密码在实验范围内使用 MD5，仅用于课程演示；生产环境应改为 BCrypt/PBKDF2 加盐。
- 数据库连接参数在 `src/main/resources/db.properties` 中，实验七已改为可被环境变量覆盖。
