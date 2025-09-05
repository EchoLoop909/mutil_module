package bkav.com.springboot.helper;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.sql.Connection;
import java.sql.DriverManager;

//public class ConnectDB {
//
//    private static final Logger logger = LoggerFactory.getLogger(ConnectDB.class);
//
//    public static Connection getConnection(String dbURL, String userName, String password) {
//        Connection conn = null;
//        try {
//            Class.forName("com.mysql.cj.jdbc.Driver");
//            conn = DriverManager.getConnection(dbURL, userName, password);
//            logger.info("connect successfully!");
//
//            return conn;
//        } catch (Exception ex) {
//            logger.error("connect failure!");
//            ex.printStackTrace();
//        }
//        return null;
//    }
//}

public class ConnectDB {
    private static final Logger logger = LoggerFactory.getLogger(ConnectDB.class);

    public static Connection getConnection(String url, String username, String password) {
        try {
            if (url.startsWith("jdbc:sqlserver://") && url.contains("/") && !url.contains("databaseName")) {
                String baseUrl = url.substring(0, url.indexOf("/", "jdbc:sqlserver://".length()));
                String dbName = url.substring(url.indexOf("/", "jdbc:sqlserver://".length()) + 1);
                url = baseUrl + ";databaseName=" + dbName + ";encrypt=true;trustServerCertificate=true";
                logger.info("✅ Đã chuẩn hóa URL SQL Server: " + url);
            }

            // ✅ Load driver theo loại DB
            if (url.startsWith("jdbc:mysql:")) {
                Class.forName("com.mysql.cj.jdbc.Driver");
            } else if (url.startsWith("jdbc:sqlserver:")) {
                Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
            }

            // ✅ Tạo kết nối
            Connection conn = DriverManager.getConnection(url, username, password);
            logger.info(" Kết nối thành công tới: " + url);
            return conn;

        } catch (Exception ex) {
            logger.error(" Kết nối thất bại tới: " + url);
            ex.printStackTrace();
            return null;
        }
    }

    // ✅ Tạo kết nối SQL Server đúng định dạng
    public static Connection getSqlServerConnection(String host, int port, String database, String username, String password) {
        String url = String.format(
                "jdbc:sqlserver://%s:%d;databaseName=%s;encrypt=true;trustServerCertificate=true",
                host, port, database
        );
        return getConnection(url, username, password);
    }
}