package com.kmu.gameplay.util;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * 实验三分层重构后的数据库工具类：
 * 1) 连接参数从 classpath:db.properties 读取，不再硬编码在 Java 里；
 * 2) 只负责“拿连接”，关闭动作交给调用方用 try-with-resources（JDBC4 起自动关闭）；
 * 3) 驱动加载失败直接抛出初始化错误，避免运行期才暴露。
 */
public final class DBUtil {

    private static final Properties PROPS = new Properties();

    static {
        try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in == null) {
                throw new IllegalStateException("classpath 下找不到 db.properties");
            }
            PROPS.load(in);
            Class.forName(PROPS.getProperty("jdbc.driver"));
        } catch (IOException | ClassNotFoundException e) {
            throw new ExceptionInInitializerError("初始化数据库配置失败：" + e.getMessage());
        }
    }

    private DBUtil() {
    }

    /** 实验七部署加固：优先读环境变量/启动参数，便于同一份 WAR 部署到不同环境 */
    private static String resolve(String key, String envKey) {
        String v = System.getProperty(key);
        if (v == null || v.trim().isEmpty()) {
            v = System.getenv(envKey);
        }
        if (v == null || v.trim().isEmpty()) {
            v = PROPS.getProperty(key);
        }
        return v;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                resolve("jdbc.url", "DB_URL"),
                resolve("jdbc.username", "DB_USER"),
                resolve("jdbc.password", "DB_PASSWORD"));
    }
}
