import java.sql.*;


public class JDBCUtil {

        private static String url = "jdbc:mysql://localhost:3306/employeeapp";
        private static String username = "jeevan";
        private static String password = "Jeev@2304";

       public static Connection getConnection() throws SQLException{
           return DriverManager.getConnection(url,username,password);
       }
}

