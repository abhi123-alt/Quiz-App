import com.quizapp.util.DBConnection;

import java.sql.Connection;

public class testConnection {
        public static void main(String[] args) {
            try (Connection con = DBConnection.getConnection()) {
                System.out.println("Neon PostgreSQL Connected Successfully!");
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
}