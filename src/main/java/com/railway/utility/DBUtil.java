package com.railway.utility;
import java.io.InputStream; import java.sql.*; import java.util.Properties;
public class DBUtil {
  private static final Properties P = new Properties();
  static {
    try (InputStream in = DBUtil.class.getClassLoader().getResourceAsStream("application.properties")) {
      if (in != null) P.load(in);
      Class.forName(value("DB_DRIVER", "db.driver"));
    } catch (Exception e) { throw new ExceptionInInitializerError(e); }
  }
  private static String value(String environmentName, String propertyName) {
    String value = System.getenv(environmentName);
    return value == null || value.trim().isEmpty() ? P.getProperty(propertyName) : value.trim();
  }
  public static Connection getConnection() throws SQLException {
    return DriverManager.getConnection(value("DB_URL", "db.url"), value("DB_USER", "db.user"), value("DB_PASSWORD", "db.password"));
  }
}
