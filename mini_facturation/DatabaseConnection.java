
/*package database;*/
import java.sql.Connection;
import java.sql.DriverManager;
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://localhost:3307/mini_facturation?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";
    private static Connection connection = null;
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("Connexion réussie !");
            }
        } catch (Exception e) {
            System.out.println("Erreur connexion BD : " + e.getMessage());
            e.printStackTrace();
        }
        return connection;
    }
}
