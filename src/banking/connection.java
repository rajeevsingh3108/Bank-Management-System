package banking;

import java.io.FileInputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.util.Properties;

public class connection {
    private static Connection con;

    public static Connection getConnection() {
        if (con != null) return con;
        try {
            String url  = "jdbc:mysql://127.0.0.1:3306/BANK?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            String user = "root";
            String pass = "YOUR_PASSWORD"; // change

            try (FileInputStream fis = new FileInputStream("db.properties")) {
                Properties p = new Properties();
                p.load(fis);
                url  = p.getProperty("db.url",  url);
                user = p.getProperty("db.user", user);
                pass = p.getProperty("db.pass", pass);
            } catch (Exception ignore) {}

            Class.forName("com.mysql.cj.jdbc.Driver");
            con = DriverManager.getConnection(url, user, pass);
        } catch (Exception e) {
            throw new RuntimeException("DB connection failed: " + e.getMessage(), e);
        }
        return con;
    }
}
