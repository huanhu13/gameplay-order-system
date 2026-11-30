# 部署文档 DEPLOY.md

目标：一个没有参与本项目开发的人，按本文从零部署出可访问的系统。

## 1. 环境前提

| 组件 | 版本要求 | 本文验证版本 |
| --- | --- | --- |
| JDK | 8 或 11（必须，不支持 17+ 直接用 Tomcat9 的旧版 JSP 编译） | OpenJDK 1.8.0_504 |
| Maven | 3.8+ | 3.9.16 |
| Tomcat | **9.x**（不得用 10/11） | 9.0.122 |
| MySQL | 8.x | 8.0.45 |
| 操作系统 | Windows 10/11 或 Linux | Windows 11 |

检查命令：

```bat
java -version
mvn -v
```

## 2. 数据库初始化

```bat
mysql -uroot -p --default-character-set=utf8mb4 < db\lab2_playmate.sql
mysql -uroot -p --default-character-set=utf8mb4 < db\lab3_user.sql
mysql -uroot -p --default-character-set=utf8mb4 < db\lab5_orders.sql
```

三条脚本分别建立：`playmate`（陪玩师）、`sys_user`（登录用户，含 admin / 123456）、`orders`（订单，带外键）。

验证：

```sql
USE gameplayorder;
SHOW TABLES;              -- 应有 playmate、sys_user、orders
SELECT username, nickname FROM sys_user;
```

## 3. 连接配置

编辑 `src/main/resources/db.properties`：

```properties
jdbc.url=jdbc:mysql://localhost:3306/gameplayorder?useUnicode=true&characterEncoding=UTF-8&serverTimezone=Asia/Shanghai&useSSL=false&allowPublicKeyRetrieval=true
jdbc.username=root
jdbc.password=你的密码
```

## 4. 构建

```bat
mvn clean package -DskipTests
```

产物：`target/gameplay.war`。控制台应出现 `BUILD SUCCESS`。

## 5. 部署与启动

```bat
set JAVA_HOME=D:\JavaEE\jdk8\jdk8u504-b01
set CATALINA_HOME=D:\JavaEE\apache-tomcat-9.0.122
copy target\gameplay.war %CATALINA_HOME%\webapps\
%CATALINA_HOME%\bin\startup.bat
```

Tomcat 日志 `logs/catalina.YYYY-MM-DD.log` 中应出现：

```
web应用程序存档文件[...\gameplay.war]的部署已在[xxxx]ms内完成
```

## 6. 访问验证

| 地址 | 预期 |
| --- | --- |
| http://localhost:8080/gameplay/login | 登录页 |
| 未登录直接访问 http://localhost:8080/gameplay/orders | 302 跳登录页，提示“请先登录后再访问” |
| 用 admin / 123456 登录 | 进入陪玩师列表，右上角显示当前用户 |
| 新增订单时填过去的时间 | 页面提示“预约时间不能早于当前时间” |

## 7. 常见问题

| 现象 | 原因 | 处理 |
| --- | --- | --- |
| 访问 404 `请求的资源不可用` | 上下文路径写错或 WAR 未解压 | 确认访问路径为 `/gameplay/...`，检查 `webapps/gameplay` 目录已生成 |
| 启动报 `ClassNotFoundException: com.mysql.cj.jdbc.Driver` | 驱动未打进 WAR | 确认 `pom.xml` 中 mysql 依赖 scope 为 `compile`（默认） |
| 页面中文乱码 | 请求/响应编码不一致 | 检查 `EncodingFilter` 是否为第一个 filter |
| `Access denied for user 'root'@'localhost'` | 密码错误或未授权 | 修改 `db.properties`；确认 MySQL80 服务已启动 |
| 端口 8080 被占用 | 已有 Tomcat/进程占用 | 改 `conf/server.xml` 中 Connector port，或用 `netstat -ano | findstr :8080` 找到进程 |
| `Table 'gameplayorder.orders' doesn't exist` | 只执行了部分脚本 | 依次执行第 2 节三条 SQL |
| 登录后刷新又回登录页 | Cookie 被浏览器拦截 | 确认访问的是 `localhost` 而非 `127.0.0.1` 混用 |
